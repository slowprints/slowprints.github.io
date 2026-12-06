/**
 * Slow Prints mail relay (Google Apps Script).
 *
 * The store backend POSTs an order confirmation here over HTTPS, and this script sends it from the
 * Gmail account that owns the script. Used because the backend's host (Render's free plan) blocks
 * the normal email (SMTP) ports.
 *
 * Setup: see README.md in this folder. The secret is NOT in this file: it lives in
 * Project Settings -> Script Properties -> RELAY_SECRET (the same value as MAIL_RELAY_SECRET on Render).
 *
 * Request body (JSON):
 *   { "secret", "to", "subject", "text", "html"?, "fromName"?, "replyTo"? }
 * Response (JSON): { "ok": true } or { "ok": false, "error": "..." }
 */

var LIMITS = { subject: 200, text: 20000, html: 100000, fromName: 100 };
var EMAIL_PATTERN = /^[^@\s,;<>"]+@[^@\s,;<>"]+\.[^@\s,;<>"]+$/;

function doPost(e) {
  try {
    var expected = PropertiesService.getScriptProperties().getProperty('RELAY_SECRET');
    if (!expected || expected.length < 32) {
      return reply_(false, 'RELAY_SECRET script property is missing or shorter than 32 characters');
    }

    var req = JSON.parse((e && e.postData && e.postData.contents) || '{}');
    if (!safeEquals_(String(req.secret || ''), expected)) {
      return reply_(false, 'unauthorized');
    }

    // exactly one recipient per request, so a leaked secret can't be used for bulk mail
    var to = String(req.to || '').trim();
    if (!EMAIL_PATTERN.test(to)) return reply_(false, 'invalid recipient');

    var subject = String(req.subject || '').trim();
    var text = String(req.text || '');
    var html = req.html ? String(req.html) : '';
    var fromName = String(req.fromName || 'Slow Prints').trim();
    if (!subject || !text) return reply_(false, 'subject and text are required');
    if (subject.length > LIMITS.subject || text.length > LIMITS.text || html.length > LIMITS.html
        || fromName.length > LIMITS.fromName) {
      return reply_(false, 'message too long');
    }

    if (MailApp.getRemainingDailyQuota() < 1) return reply_(false, 'daily email quota used up');

    var options = { name: fromName };
    if (html) options.htmlBody = html;
    var replyTo = String(req.replyTo || '').trim();
    if (replyTo && EMAIL_PATTERN.test(replyTo)) options.replyTo = replyTo;

    MailApp.sendEmail(to, subject, text, options);
    return reply_(true);
  } catch (err) {
    return reply_(false, 'relay error: ' + (err && err.message ? err.message : err));
  }
}

// opening the web app URL in a browser just says it's alive
function doGet() {
  return reply_(false, 'mail relay is running; send a POST');
}

function reply_(ok, error) {
  var body = ok ? { ok: true } : { ok: false, error: error };
  return ContentService.createTextOutput(JSON.stringify(body)).setMimeType(ContentService.MimeType.JSON);
}

// compares every character so the time taken doesn't reveal how much of a guess was right
function safeEquals_(a, b) {
  if (a.length !== b.length) return false;
  var diff = 0;
  for (var i = 0; i < a.length; i++) diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return diff === 0;
}

/**
 * Optional: run this once from the editor (select it, click Run) to check sending works.
 * It emails yourself; check your inbox.
 */
function sendTestEmail() {
  var me = Session.getActiveUser().getEmail();
  MailApp.sendEmail(me, 'Slow Prints mail relay test', 'The relay can send email.', { name: 'Slow Prints' });
  Logger.log('Sent a test email to ' + me + '. Emails left today: ' + MailApp.getRemainingDailyQuota());
}
