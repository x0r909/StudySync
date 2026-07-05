const { onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

/**
 * Sends FCM when task assignee changes.
 * Client payload: { groupId, columnId, taskId }
 */
exports.onTaskAssigned = onDocumentUpdated(
  {
    document: "groups/{groupId}/columns/{columnId}/tasks/{taskId}",
    region: "asia-southeast2",
  },
  async (event) => {
    const before = event.data.before.data();
    const after = event.data.after.data();

    if (before.assignedTo === after.assignedTo || !after.assignedTo) {
      return null;
    }

    const userDoc = await getFirestore()
      .collection("users")
      .doc(after.assignedTo)
      .get();
    const token = userDoc.data()?.fcmToken;
    if (!token) return null;

    return getMessaging().send({
      token,
      notification: {
        title: "Tugas baru untukmu",
        body: after.title || "Kamu ditugaskan ke tugas baru",
      },
      data: {
        groupId: event.params.groupId,
        columnId: event.params.columnId,
        taskId: event.params.taskId,
      },
    });
  },
);

/**
 * Notifies group admins when a new member joins.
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
      const adminDoc = await db.collection("users").doc(adminUid).get();
      const token = adminDoc.data()?.fcmToken;
      if (token) tokens.push(token);
    }

    if (tokens.length === 0) return null;

    return getMessaging().sendEachForMulticast({
      tokens,
      notification: {
        title: "Anggota baru bergabung",
        body: `${newMemberName} bergabung ke ${after.name || "grup"}`,
      },
      data: {
        groupId: event.params.groupId,
      },
    });
  },
);
