/**
 * One-time setup: initialize Identity Platform + enable reCAPTCHA for email/password.
 *
 * Prerequisites (run once from repo root):
 *   gcloud services enable recaptchaenterprise.googleapis.com identitytoolkit.googleapis.com --project=studysync-kanban-app
 *   gcloud beta services identity create --service=identitytoolkit.googleapis.com --project=studysync-kanban-app
 *
 * Then either run this script (needs ADC) or use curl:
 *   curl -X POST "https://identitytoolkit.googleapis.com/v2/projects/studysync-kanban-app/identityPlatform:initializeAuth" ...
 *   curl -X PATCH ".../config?updateMask=signIn.email,recaptchaConfig" ...
 */
const { initializeApp, applicationDefault } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");

initializeApp({ credential: applicationDefault() });

const updateConfigRequest = {
  recaptchaConfig: {
    emailPasswordEnforcementState: "AUDIT",
    managedRules: [{ endScore: 0.5, action: "BLOCK" }],
  },
};

getAuth()
  .projectConfigManager()
  .updateProjectConfig(updateConfigRequest)
  .then((response) => {
    console.log("reCAPTCHA config updated:", response.recaptchaConfig);
    console.log("Key provisioning can take a few minutes. Then retry sign-up.");
  })
  .catch((error) => {
    console.error("Failed to update reCAPTCHA config:", error);
    process.exit(1);
  });
