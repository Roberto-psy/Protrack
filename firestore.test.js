const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const WORKSPACE_ID = "jh_high_school";
const TEACHER_UID = "alice_teacher_123";
const STUDENT_UID = "bob_student_456";
const OTHER_STUDENT_UID = "carol_student_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

async function seedMembers() {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const ws = ctx.firestore().collection("workspaces").doc(WORKSPACE_ID);
    await ws.collection("members").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      workspaceId: WORKSPACE_ID,
      role: "TEACHER",
      fullName: "Ma'am Elena Cruz",
      section: "Grade 11 - TechPro",
      studentCode: "T-001",
      createdAt: created,
      updatedAt: created,
    });
    await ws.collection("members").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      workspaceId: WORKSPACE_ID,
      role: "STUDENT",
      fullName: "Bob Student",
      section: "Grade 11 - TechPro",
      studentCode: "2025-1009",
      createdAt: created,
      updatedAt: created,
    });
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write workspace or user profile collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ws = unauthDb.collection("workspaces").doc(WORKSPACE_ID);
  await assertFails(ws.collection("tasks").where("workspaceId", "==", WORKSPACE_ID).get());
  await assertFails(unauthDb.collection("users").doc(TEACHER_UID).collection("profile").get());
  await assertFails(
    ws.collection("tasks").doc("task_1").set({
      userId: TEACHER_UID,
      workspaceId: WORKSPACE_ID,
      tleArea: "Cookery",
      title: "Unauthorized",
      instructions: "Test",
      section: "Grade 11 - TechPro",
      deadlineText: "Apr 30, 2025",
      deadlineMillis: 1745971200000,
      status: "ASSIGNED",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Private user profile PII is strictly isolated to owner", async () => {
  const created = new Date(Date.now() - 5000);
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();

  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).collection("profile").doc("info").set({
      userId: STUDENT_UID,
      fullName: "Bob Student",
      role: "STUDENT",
      section: "Grade 11 - TechPro",
      studentNumber: "2025-1009",
      email: "bob@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Another user cannot read Bob's private profile PII
  await assertFails(teacherDb.collection("users").doc(STUDENT_UID).collection("profile").doc("info").get());
  await assertFails(teacherDb.collection("users").doc(STUDENT_UID).collection("profile").get());
});

test("Student registers in workspace and Teacher creates task visible to Student across devices", async () => {
  await seedMembers();
  const created = new Date(Date.now() - 5000);
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const teacherWs = teacherDb.collection("workspaces").doc(WORKSPACE_ID);
  const studentWs = studentDb.collection("workspaces").doc(WORKSPACE_ID);

  // Student saves public roster record (including optional blank studentCode)
  await assertSucceeds(
    studentWs.collection("students").doc(`stu_${STUDENT_UID}`).set({
      userId: STUDENT_UID,
      workspaceId: WORKSPACE_ID,
      fullName: "Bob Student",
      section: "Grade 11 - TechPro",
      studentCode: "",
      progressPercent: 0,
      completedCount: 0,
      totalTasksCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    studentWs.collection("students").doc(`stu_${STUDENT_UID}`).update({
      studentCode: "2025-1009",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Teacher creates task; Student cannot create/delete tasks
  await assertSucceeds(
    teacherWs.collection("tasks").doc("task_salad_1").set({
      userId: TEACHER_UID,
      workspaceId: WORKSPACE_ID,
      tleArea: "Cookery",
      title: "Prepare a Healthy Salad",
      instructions: "Follow the recipe and submit a photo",
      section: "Grade 11 - TechPro",
      deadlineText: "Apr 30, 2025 • 5:00 PM",
      deadlineMillis: 1745971200000,
      status: "ASSIGNED",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    studentWs.collection("tasks").doc("task_fake").set({
      userId: STUDENT_UID,
      workspaceId: WORKSPACE_ID,
      tleArea: "Cookery",
      title: "Student Hacked Task",
      instructions: "Nope",
      section: "Grade 11",
      deadlineText: "Apr 30, 2025",
      deadlineMillis: 1745971200000,
      status: "ASSIGNED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Student lists tasks with matching workspaceId query; unfiltered query fails
  await assertSucceeds(studentWs.collection("tasks").where("workspaceId", "==", WORKSPACE_ID).get());
  await assertFails(studentWs.collection("tasks").get());

  // Teacher updates and deletes only allowed
  await assertSucceeds(
    teacherWs.collection("tasks").doc("task_salad_1").update({
      title: "Prepare Garden Salad",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(studentWs.collection("tasks").doc("task_salad_1").delete());
});

test("Student submits late evidence, Teacher evaluates & approves, completed submission cannot be altered by Student", async () => {
  await seedMembers();
  const created = new Date(Date.now() - 5000);
  const teacherWs = testEnv.authenticatedContext(TEACHER_UID).firestore().collection("workspaces").doc(WORKSPACE_ID);
  const studentWs = testEnv.authenticatedContext(STUDENT_UID).firestore().collection("workspaces").doc(WORKSPACE_ID);
  const otherStudentWs = testEnv.authenticatedContext(OTHER_STUDENT_UID).firestore().collection("workspaces").doc(WORKSPACE_ID);

  const subId = `sub_salad_${STUDENT_UID}`;

  // Student cannot self-approve on create
  await assertFails(
    studentWs.collection("submissions").doc("sub_bad").set({
      userId: STUDENT_UID,
      workspaceId: WORKSPACE_ID,
      studentUid: STUDENT_UID,
      taskId: "task_salad_1",
      taskTitle: "Prepare a Healthy Salad",
      studentName: "Bob Student",
      section: "Grade 11 - TechPro",
      submittedAtText: "Apr 30, 2025 • 6:10 PM (Late)",
      status: "APPROVED",
      creativityScore: 25,
      presentationScore: 25,
      timelinessScore: 25,
      qualityScore: 25,
      totalScore: 100,
      rating: 5,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Student submits late evidence cleanly
  await assertSucceeds(
    studentWs.collection("submissions").doc(subId).set({
      userId: STUDENT_UID,
      workspaceId: WORKSPACE_ID,
      studentUid: STUDENT_UID,
      taskId: "task_salad_1",
      taskTitle: "Prepare a Healthy Salad",
      studentName: "Bob Student",
      section: "Grade 11 - TechPro",
      caption: "Late submission with garden salad photo",
      photoUri: "sample://salad",
      submittedAtText: "Apr 30, 2025 • 6:10 PM (Late)",
      status: "PENDING_REVIEW",
      creativityScore: 25,
      presentationScore: 25,
      timelinessScore: 18,
      qualityScore: 25,
      totalScore: 93,
      rating: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Teacher monitors all submissions in workspace
  await assertSucceeds(teacherWs.collection("submissions").where("workspaceId", "==", WORKSPACE_ID).get());

  // Unapproved submission can be resubmitted by Student
  await assertSucceeds(
    studentWs.collection("submissions").doc(subId).update({
      caption: "Updated photo caption",
      status: "PENDING_REVIEW",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Other student cannot read or tamper with Bob's submission
  await assertFails(otherStudentWs.collection("submissions").doc(subId).get());

  // Teacher evaluates and approves submission
  await assertSucceeds(
    teacherWs.collection("submissions").doc(subId).update({
      status: "APPROVED",
      creativityScore: 24,
      presentationScore: 25,
      timelinessScore: 20,
      qualityScore: 24,
      totalScore: 93,
      feedback: "Good late submission!",
      rating: 5,
      teacherUid: TEACHER_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Once APPROVED (Completed), Student can no longer resubmit/alter it
  await assertFails(
    studentWs.collection("submissions").doc(subId).update({
      caption: "Trying to alter completed submission",
      status: "PENDING_REVIEW",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Teacher and Student exchange direct messages in shared workspace", async () => {
  await seedMembers();
  const created = new Date(Date.now() - 5000);
  const teacherWs = testEnv.authenticatedContext(TEACHER_UID).firestore().collection("workspaces").doc(WORKSPACE_ID);
  const studentWs = testEnv.authenticatedContext(STUDENT_UID).firestore().collection("workspaces").doc(WORKSPACE_ID);

  await assertSucceeds(
    studentWs.collection("messages").doc("msg_1").set({
      userId: STUDENT_UID,
      workspaceId: WORKSPACE_ID,
      conversationId: `teacher_elena__stu_${STUDENT_UID}`,
      teacherId: "teacher_elena",
      teacherName: "Ma'am Elena Cruz",
      studentId: `stu_${STUDENT_UID}`,
      studentUid: STUDENT_UID,
      studentName: "Bob Student",
      section: "Grade 11 - TechPro",
      senderRole: "STUDENT",
      senderName: "Bob Student",
      messageText: "Ma'am, na-submit na nako ang akong task!",
      sentAtMillis: 1745971200000,
      sentAtText: "6:12 PM",
      readByReceiver: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Teacher reads & marks message read
  await assertSucceeds(teacherWs.collection("messages").where("workspaceId", "==", WORKSPACE_ID).get());
  await assertSucceeds(
    teacherWs.collection("messages").doc("msg_1").update({
      readByReceiver: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Student reads only their messages
  await assertSucceeds(studentWs.collection("messages").where("studentUid", "==", STUDENT_UID).get());
});

test("Only authorized teacher Gmail can claim TEACHER role and rotate authorized email", async () => {
  const created = new Date(Date.now() - 5000);
  const strangerUid = "stranger_999";
  const newTeacherUid = "new_teacher_888";

  const strangerDb = testEnv
    .authenticatedContext(strangerUid, { email: "stranger@gmail.com", email_verified: true })
    .firestore()
    .collection("workspaces")
    .doc(WORKSPACE_ID);

  const bootstrapTeacherDb = testEnv
    .authenticatedContext(TEACHER_UID, { email: "lumilisroberto@gmail.com", email_verified: true })
    .firestore()
    .collection("workspaces")
    .doc(WORKSPACE_ID);

  const newTeacherDb = testEnv
    .authenticatedContext(newTeacherUid, { email: "newteacher@gmail.com", email_verified: true })
    .firestore()
    .collection("workspaces")
    .doc(WORKSPACE_ID);

  // Stranger Gmail cannot claim TEACHER role or read/write config
  await assertFails(
    strangerDb.collection("members").doc(strangerUid).set({
      userId: strangerUid,
      workspaceId: WORKSPACE_ID,
      role: "TEACHER",
      fullName: "Fake Teacher",
      section: "Grade 11 - TechPro",
      studentCode: "stranger@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(strangerDb.collection("config").doc("teacher_auth").get());

  // Bootstrap teacher Gmail CAN claim TEACHER role and create teacher_auth config
  await assertSucceeds(
    bootstrapTeacherDb.collection("members").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      workspaceId: WORKSPACE_ID,
      role: "TEACHER",
      fullName: "Teacher Roberto",
      section: "Grade 11 - TechPro",
      studentCode: "lumilisroberto@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bootstrapTeacherDb.collection("config").doc("teacher_auth").set({
      workspaceId: WORKSPACE_ID,
      authorizedEmail: "lumilisroberto@gmail.com",
      updatedByUid: TEACHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bootstrap teacher rotates authorized email to newteacher@gmail.com
  await assertSucceeds(
    bootstrapTeacherDb.collection("config").doc("teacher_auth").update({
      authorizedEmail: "newteacher@gmail.com",
      updatedByUid: TEACHER_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Old email is no longer authorized, while newteacher@gmail.com IS now authorized
  await assertFails(bootstrapTeacherDb.collection("config").doc("teacher_auth").get());
  await assertSucceeds(newTeacherDb.collection("config").doc("teacher_auth").get());
  await assertSucceeds(
    newTeacherDb.collection("members").doc(newTeacherUid).set({
      userId: newTeacherUid,
      workspaceId: WORKSPACE_ID,
      role: "TEACHER",
      fullName: "New Teacher",
      section: "Grade 11 - TechPro",
      studentCode: "newteacher@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );
});

