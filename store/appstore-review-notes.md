# Notas para App Review — Dotrino (iOS)

Texto del campo **Notes** de «App Review Information» en App Store Connect. El vídeo va en
«Attachment»; sale de `ios/DotrinoUITests/ReviewRecordingUITests.swift` (paso `take`, receta en
`appstore-review-reply.md`). La cuenta de demostración (`apple@6C48-BB6B-4085`) y su contraseña van
en «Sign-In Information»; la bóveda de demostración tiene que estar encendida durante la revisión.

```
1. SCREEN RECORDING
Attached. Captured on a physical iPhone 11 with the build submitted for review, in English. It shows:
the Home tab; the Requests tab before signing in; Profile tab > profile button > "Create profile" (a
key pair made on the phone, name only, no email or password); profile button > "Sign in" with the
demo account; Requests: a request from "Servidor de prueba" approved; the Vault tab; the profile
deleted (Profile tab > "Your profiles" > "Delete" > "Yes, delete it"); a second request denied;
profile button > "Sign out".

2. PURPOSE AND AUDIENCE
Dotrino is the phone app of Dotrino, open-source (MIT) apps built around the privacy of the user's
data. It is for people who keep their passwords and keys in their own Dotrino vault, a free program
on their own computer. The phone shows when a program or device wants to use one of those keys, and
only what the user approves is delivered. It also carries the user's profile.

3. HOW TO ACCESS THE MAIN FEATURES
Four tabs: Home, Profile, Vault, Requests.
- Profile tab > round profile button (top right) > "Sign in". Enter the demo address and password
  from Sign-In Information, check "Remember", tap "Sign in".
- Requests tab: the demo account shows a request from "Servidor de prueba". Tap "Approve" or
  "Deny". A new sample request arrives about every 3 minutes. "Last 24 hours" lists past answers.
- "Turn on Face ID to approve" makes approving ask for Face ID.
- Vault tab: the devices of the account in use.
- Home and Profile work without signing in. ES / EN switch the language.
- The button with two speech bubbles on the Requests bar opens "Share and feedback": our Discord,
  report a bug, share the app.

4. EXTERNAL SERVICES
- Apple Push Notification service, to say a request is waiting. It carries no content.
- proxy.dotrino.com, our own open-source relay. End-to-end encrypted: the relay cannot read it.
- dotrino.com, profile.dotrino.com, vault.dotrino.com, id.dotrino.com and rep.dotrino.com:
  our own pages and services, shown in the tabs, with our own self-hosted, cookieless page counter.
- The user's own vault, on the user's computer.
No third-party analytics, advertising, payment or AI services.

5. PAYMENTS
None. No in-app purchases, no subscriptions, no donations, and no links to any. Only our own pages
listed above open inside the app, and inside the app they show no payment options. Other pages,
including our other apps' pages, are not opened.

6. PERMISSIONS
- Camera: to scan the pairing QR code of the user's vault.
- Bluetooth and Local Network: to find the user's vault nearby or on the same Wi-Fi when pairing
  ("Discover nearby"), with no code to scan.
- Face ID: to confirm it is the user before approving a request, only if they turn it on.
- Notifications: the system prompt, for the request alerts.

7. REGIONAL DIFFERENCES
None. Same in every region, in Spanish and English.

8. REGULATED INDUSTRY / THIRD-PARTY MATERIAL
Not applicable. No protected third-party material. All code is our own (MIT).
```
