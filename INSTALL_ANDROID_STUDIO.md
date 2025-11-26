# Installing Android Studio on Fedora

## Method 1: Flatpak (Recommended - Easiest)

Flatpak is the easiest way to install Android Studio on Fedora.

### Step 1: Install Flatpak (if not already installed)
```bash
sudo dnf install flatpak
```

### Step 2: Add Flathub repository
```bash
flatpak remote-add --if-not-exists flathub https://flathub.org/repo/flathub.flatpakrepo
```

### Step 3: Install Android Studio
```bash
flatpak install flathub com.google.AndroidStudio
```

### Step 4: Launch Android Studio
```bash
flatpak run com.google.AndroidStudio
```

**Pros:**
- Easy installation
- Automatic updates
- Sandboxed (isolated from system)

**Cons:**
- May have some permission issues with file access
- Slightly larger download

---

## Method 2: Official Installer (Traditional)

### Step 1: Download Android Studio
```bash
cd ~/Downloads
wget https://redirector.gvt1.com/edgedl/android/studio/ide-zips/2023.1.1.28/android-studio-2023.1.1.28-linux.tar.gz
```

Or download manually from: https://developer.android.com/studio

### Step 2: Extract
```bash
tar -xzf android-studio-*.tar.gz
sudo mv android-studio /opt/
```

### Step 3: Create desktop entry
```bash
sudo tee /usr/share/applications/android-studio.desktop << EOF
[Desktop Entry]
Version=1.0
Type=Application
Name=Android Studio
Icon=/opt/android-studio/bin/studio.png
Exec="/opt/android-studio/bin/studio.sh" %f
Comment=The Official IDE for Android
Categories=Development;IDE;
Terminal=false
EOF
```

### Step 4: Install required dependencies
```bash
sudo dnf install java-17-openjdk java-17-openjdk-devel
```

### Step 5: Launch
```bash
/opt/android-studio/bin/studio.sh
```

Or find it in your applications menu.

---

## Method 3: Using Snap (Alternative)

If you have snap installed:

```bash
sudo snap install android-studio --classic
```

---

## After Installation

### 1. First Launch Setup
- Android Studio will download Android SDK components
- This may take 10-20 minutes depending on your internet
- Accept licenses when prompted

### 2. Install Android SDK
- Go to: **Tools → SDK Manager**
- Install:
  - Android SDK Platform-Tools
  - Android SDK Build-Tools
  - Android 14 (API 34) - or latest
  - Android 7.0 (API 24) - minimum for our app

### 3. Configure Android Emulator (Optional)
- Go to: **Tools → Device Manager**
- Create a virtual device (AVD)
- Choose a device (e.g., Pixel 5)
- Download a system image (e.g., Android 14)

### 4. Open the Project
- File → Open
- Navigate to: `/home/slibonat/github/chess-lamp-android`
- Click OK
- Wait for Gradle sync (first time takes a few minutes)

---

## Troubleshooting

### Java Issues
If you get Java errors:
```bash
sudo dnf install java-17-openjdk java-17-openjdk-devel
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
```

### Permission Issues (Flatpak)
If Flatpak version has file access issues:
```bash
flatpak override com.google.AndroidStudio --filesystem=home
```

### Gradle Sync Fails
- Check internet connection
- File → Invalidate Caches / Restart
- Try: Build → Clean Project

---

## Quick Start Commands

**Install via Flatpak (easiest):**
```bash
sudo dnf install flatpak -y
flatpak remote-add --if-not-exists flathub https://flathub.org/repo/flathub.flatpakrepo
flatpak install flathub com.google.AndroidStudio -y
flatpak run com.google.AndroidStudio
```

---

## Next Steps After Installation

1. Open Android Studio
2. Open the chess-lamp-android project
3. Update `ApiClient.kt` with your server IP
4. Build and run!

