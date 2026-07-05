/**
 * StudySync Cloud Functions — push notification via FCM.
 *
 * Trigger Firestore → baca token dari `userPrivate/{uid}` → kirim FCM.
 * Region: asia-southeast2 (sama dengan Firestore database).
 */
const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

/** Path koleksi tugas Kanban; dipakai oleh trigger create dan update. */
const TASK_PATH = "groups/{groupId}/columns/{columnId}/tasks/{taskId}";

/**
 * Mengambil FCM registration token untuk uid tertentu.
 * Prioritas: `userPrivate/{uid}` → fallback legacy `users/{uid}.fcmToken`.
 *
 * @param {string} uid Firebase Auth UID penerima notifikasi
 * @returns {Promise<string|null>} Token FCM atau null jika belum pernah disinkronkan client
 */
async function getFcmToken(uid) {
  const privateDoc = await getFirestore()
    .collection("userPrivate")
    .doc(uid)
    .get();
  if (privateDoc.exists) {
    const token = privateDoc.data()?.fcmToken;
    if (token) return token;
  }
  const legacyDoc = await getFirestore().collection("users").doc(uid).get();
  return legacyDoc.data()?.fcmToken ?? null;
}

/**
 * Mengirim notifikasi "Tugas baru untukmu" ke assignee.
 *
 * @param {{ groupId: string, columnId: string, taskId: string }} params ID dokumen Firestore
 * @param {{ assignedTo?: string, title?: string }} task Data tugas setelah create/update
 * @returns {Promise<string|null>} FCM message ID, atau null jika dilewati
 */
async function sendTaskAssignedNotification(params, task) {
  const { groupId, columnId, taskId } = params;
  const assigneeUid = task.assignedTo;

  if (!assigneeUid) {
    console.log("onTaskAssigned: skipped, no assignee", { groupId, columnId, taskId });
    return null;
  }

  const token = await getFcmToken(assigneeUid);
  if (!token) {
    console.warn("onTaskAssigned: no FCM token for assignee", { assigneeUid, groupId, taskId });
    return null;
  }

  try {
    const messageId = await getMessaging().send({
      token,
      notification: {
        title: "Tugas baru untukmu",
        body: task.title || "Kamu ditugaskan ke tugas baru",
      },
      data: {
        groupId,
        columnId,
        taskId,
      },
    });
    console.log("onTaskAssigned: sent", { messageId, assigneeUid, groupId, taskId });
    return messageId;
  } catch (error) {
    console.error("onTaskAssigned: FCM send failed", {
      assigneeUid,
      groupId,
      taskId,
      error: error.message,
    });
    throw error;
  }
}

/**
 * Trigger: dokumen tugas baru dibuat.
 * Mengirim FCM jika tugas langsung dibuat dengan field `assignedTo`.
 */
exports.onTaskCreatedWithAssignee = onDocumentCreated(
  {
    document: TASK_PATH,
    region: "asia-southeast2",
  },
  async (event) => {
    const task = event.data.data();
    if (!task?.assignedTo) {
      return null;
    }
    return sendTaskAssignedNotification(event.params, task);
  },
);

/**
 * Trigger: dokumen tugas di-update.
 * Mengirim FCM hanya jika `assignedTo` berubah (mis. null → uid atau uid A → uid B).
 */
exports.onTaskAssigned = onDocumentUpdated(
  {
    document: TASK_PATH,
    region: "asia-southeast2",
  },
  async (event) => {
    const before = event.data.before.data();
    const after = event.data.after.data();

    if (before.assignedTo === after.assignedTo || !after.assignedTo) {
      return null;
    }

    return sendTaskAssignedNotification(event.params, after);
  },
);

/**
 * Trigger: dokumen grup di-update.
 * Mengirim FCM ke semua admin saat ada anggota baru di array `members`.
 */
exports.onMemberJoined = onDocumentUpdated(
  {
    document: "groups/{groupId}",
    region: "asia-southeast2",
  },
  async (event) => {
    const before = event.data.before.data();
    const after = event.data.after.data();
    const beforeMembers = before.members || [];
    const afterMembers = after.members || [];

    if (afterMembers.length <= beforeMembers.length) {
      return null;
    }

    const newMemberUid = afterMembers.find((uid) => !beforeMembers.includes(uid));
    if (!newMemberUid) return null;

    const db = getFirestore();
    const newMemberDoc = await db.collection("users").doc(newMemberUid).get();
    const newMemberName = newMemberDoc.data()?.name || "Anggota baru";

    const admins = (after.admins || []).filter((uid) => uid !== newMemberUid);
    const tokens = [];

    for (const adminUid of admins) {
      const token = await getFcmToken(adminUid);
      if (token) {
        tokens.push(token);
      } else {
        console.warn("onMemberJoined: no FCM token for admin", { adminUid });
      }
    }

    if (tokens.length === 0) {
      console.warn("onMemberJoined: no admin tokens available", {
        groupId: event.params.groupId,
        newMemberUid,
      });
      return null;
    }

    try {
      const response = await getMessaging().sendEachForMulticast({
        tokens,
        notification: {
          title: "Anggota baru bergabung",
          body: `${newMemberName} bergabung ke ${after.name || "grup"}`,
        },
        data: {
          groupId: event.params.groupId,
        },
      });
      console.log("onMemberJoined: sent", {
        groupId: event.params.groupId,
        successCount: response.successCount,
        failureCount: response.failureCount,
      });
      return response;
    } catch (error) {
      console.error("onMemberJoined: FCM send failed", {
        groupId: event.params.groupId,
        error: error.message,
      });
      throw error;
    }
  },
);
