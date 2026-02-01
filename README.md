# Agora Live Stream App

Android app for interactive live streaming using Agora Video SDK. Users join a channel with a username, see a 2x2 video grid (up to 4 users), and can mute/unmute audio, toggle video, switch camera, or leave the room (with exit confirmation).

---

## Setup instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd AgoraLiveStreamApp
   ```

2. **Open in Android Studio**
   - Open the project in Android Studio (Arctic Fox or later recommended).
   - Let Gradle sync finish.

3. **Configure Agora**
   - Create an account and project at [Agora Console](https://console.agora.io/).
   - Copy your **App ID**.
   - In the project, open `app/src/main/java/com/example/agoralivestream/utils/Constants.kt` and set:
     - `AGORA_APP_ID` to your App ID.
     - Optionally change `CHANNEL_NAME` and `MAX_USERS` if needed.

4. **Run the app**
   - Connect a device (API 24+) or start an emulator (x86_64 or arm64-v8a recommended).
   - Run the app (Run > Run 'app' or the Run button).
   - Grant camera and microphone permissions when prompted.
   - On the Join Channel screen, tap **JOIN CHANNEL**, enter a username (max 10 characters), then tap **Enter** to join the live room.

5. **Testing with multiple users**
   - Install the app on two or more devices (or use the same channel name on another client) and join the same channel name to see each other in the grid.

---

## Assumptions made

- **Agora account:** You have (or will create) an Agora account and use a valid App ID from the console.
- **Testing without token:** The app uses `TOKEN = null` for development; Agora allows this for testing. For production, a token server must issue tokens and `Constants.TOKEN` should be replaced with token fetching.
- **Channel and capacity:** A single hardcoded channel name (`test_channel_4users`) and a maximum of 4 users per channel are used. The UI and logic assume 1–4 participants (e.g. 2x2 grid for 3–4 users).
- **Permissions:** Camera and microphone are required; the app requests them at startup and does not proceed until they are granted.
- **Username:** Display names are local only (entered in the join dialog). Remote users are shown as "User &lt;uid&gt;" unless the app is extended to exchange display names via a backend or channel metadata.
- **Network:** The device has internet access and can reach Agora services (no special proxy/VPN assumed).

---

## Limitations or known issues

- **RtcEngine.create() returns null on some setups:** If the engine fails to initialize (e.g. log shows "RtcEngine.create() returned null"), common causes are:
  - Emulator ABI mismatch: use an x86_64 or arm64-v8a system image; if it still fails, try a **real device**.
  - First run: try a clean build (Build > Clean Project, then Rebuild) and run again.
- **Token:** The app does not implement a token server. For production, you must deploy Agora’s token server (or equivalent), fetch a token before joining, and pass it instead of `null` in the join flow.
- **Remote display names:** Remote users appear as "User &lt;uid&gt;". Showing remote usernames would require a separate mechanism (e.g. channel message or your backend) to map UIDs to names.
- **Reconnection:** If the app goes to background or the network drops, Agora may trigger reconnection; the UI shows reconnecting state, but prolonged failures may require the user to leave and rejoin.
- **Min SDK:** Minimum SDK is 24; older devices are not supported.
