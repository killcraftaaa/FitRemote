# Fit Remote
A lightweight media remote for Huawei Watch Fit 4 Pro (SYA-B29, 6.1.0.117) and Android. No ads, analytics or backend.

## Cloud build
Actions > Build Fit Remote > Run workflow. Download fit-remote-phone-debug. The phone variant is independent of Huawei, and tests local media controls only. The wear variant uses Huawei Wear Engine and requires registered signing credentials, an app ID, and Huawei Health. The watch source is an overlay, not a compiled HAP.

Install the phone APK, allow notification access in Android settings, start Spotify/YouTube/YouTube Music and try the controls. The app only uses media sessions; it does not read notification contents. Some apps don't expose every media action.

See watch/README.md for the watch setup. Never commit signing credentials, device IDs or private keys. Phone finder, notes, reminders, flashlight and camera remote are future features.
