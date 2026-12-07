# Order emails through Google Apps Script (free)

Render's free plan blocks the normal email ports, so the backend sends order confirmations over HTTPS to a
small Google Apps Script ([Code.gs](Code.gs)). The script sends them **from the Gmail account that owns it**,
with the sender name "Slow Prints" and replies going to `MAIL_REPLY_TO` (Proton by default).

Free, up to 100 emails a day on a personal Google account.

## 1. Make a secret

In a terminal:

```bash
openssl rand -hex 32
```

Copy the result into your password manager. It goes in two places (step 2 and step 4) and nowhere else:
not in git, not in chat.

## 2. Create the script

1. Signed in as **keith.dang11@gmail.com**, open **https://script.google.com** → **New project**.
2. Rename it (top left) to `Slow Prints mail relay`.
3. Replace everything in `Code.gs` with the contents of [Code.gs](Code.gs) → **Save** (💾).
4. **Project Settings** (⚙️, left) → **Script Properties** → **Add script property**:
   Property `RELAY_SECRET`, Value: the secret from step 1 → **Save script properties**.
5. Optional check: back in **Editor**, choose `sendTestEmail` in the function list → **Run**. Google asks for
   permission (see the note below); after that you should get a test email in your Gmail.

## 3. Publish it as a web app

1. **Deploy** (top right) → **New deployment** → ⚙️ next to "Select type" → **Web app**.
2. Description: `v1`. **Execute as: Me**. **Who has access: Anyone**.
   ("Anyone" lets your backend reach it; the script refuses every request without the secret.)
3. **Deploy** → **Authorize access** → pick your Gmail account.
   Google shows "Google hasn't verified this app" because it's your own script: **Advanced** →
   **Go to Slow Prints mail relay (unsafe)** → **Allow**. It only asks to send email as you.
4. Copy the **Web app URL** (`https://script.google.com/macros/s/…/exec`).

## 4. Point the backend at it

On Render → your service → **Environment** → add, then **Save, rebuild, and deploy**:

| Key | Value |
| --- | --- |
| `MAIL_ENABLED` | `true` |
| `MAIL_RELAY_URL` | the Web app URL from step 3 |
| `MAIL_RELAY_SECRET` | the secret from step 1 |

Leave the SMTP variables (`MAIL_HOST`, `MAIL_PASSWORD`, …) unset; with `MAIL_RELAY_URL` set they aren't used.

## 5. Test

Place an order on https://slowprints.github.io/ with your own email. In Render → **Logs** you should see
`Order #N confirmation sent to … via Google Apps Script relay`, and the email arrives from your Gmail.
It also shows up in Gmail's **Sent** folder.

If the log says `confirmation email failed`:

- `HTTP 403` (Google's "You need access" page): the deployment's **Who has access** isn't **Anyone**
  (it must not be "Anyone with Google account"), or the URL is the `/dev` test URL instead of `/exec`.
  Open the URL in a private window: it should show `mail relay is running; send a POST`.
- `unauthorized`: `MAIL_RELAY_SECRET` on Render and `RELAY_SECRET` in the script don't match.
- `RELAY_SECRET script property is missing`: step 2.4 wasn't saved.
- an HTML/"could not parse" error: the URL isn't the `/exec` web app URL, or access isn't set to "Anyone".

## Changing the script later

Edit and save `Code.gs`, then **Deploy** → **Manage deployments** → ✏️ → Version: **New version** → **Deploy**.
The URL stays the same, so nothing changes on Render.
