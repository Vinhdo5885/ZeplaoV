# ZeplaoV

**ZeplaoV** là dự án cá nhân mã nguồn mở (giấy phép **MIT**), xây dựng mới hoàn toàn bằng **Kotlin** dựa trên **Xposed API / LSPosed** nhằm nghiên cứu cơ chế runtime hooking trên Android cho ứng dụng Zalo (`com.zing.zalo`).

## Tính năng

### 1. Framework Hooks (Hoạt động ổn định qua các phiên bản Zalo)
- **Screenshot Bypass:** Gỡ `FLAG_SECURE` tại `Window.setFlags`, `Window.addFlags` và `SurfaceView.setSecure`.
- **Copy Bypass:** Vô hiệu hóa callback hạn chế chọn văn bản trong `TextView.setCustomSelectionActionModeCallback` và khôi phục `setTextIsSelectable`.

### 2. Protocol Hooks (Cấu hình động qua JSON ngay trong app)
- **Anti-Seen:** Chặn lời gọi gửi trạng thái đã xem (`mark_read`).
- **Anti-Recall:** Chặn luồng xử lý thu hồi tin nhắn (`chat.undo`).
- **Ghost Mode:** Chặn gửi trạng thái trực tuyến (`isOnline` / `lastActive`).
- **Anti-Typing:** Chặn gửi trạng thái đang nhập (`typing`).

### 3. Quản lý ClassMap dạng JSON (Không cần build lại APK)
- **Chỉnh sửa trực tiếp:** Mở hộp thoại soạn thảo JSON ngay trong app, kiểm tra cú pháp tự động trước khi lưu, có nút **Nạp mẫu**.
- **Nhập / Xuất file `.json`:** Dùng Storage Access Framework của Android (không cần xin quyền đọc bộ nhớ) để nhập hoặc xuất file `zeplaov-classmap.json`.

> Mỗi hook đều được bọc cô lập lỗi (`runCatching`) trong `ZeplaoVEntry.kt` và tự xử lý an toàn giá trị trả về kiểu nguyên thủy (`ProtocolHookHelper.kt`) để tránh crash Zalo khi class bị thay đổi sau bản cập nhật.

## Cấu trúc dự án

```text
ZeplaoV/
├── LICENSE
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── assets/xposed_init
        ├── kotlin/dev/zeplaov/app/
        │   ├── config/
        │   │   ├── ClassMap.kt            # Bảng ánh xạ class/method theo phiên bản Zalo
        │   │   └── PrefsManager.kt        # Đọc/ghi cấu hình xuyên tiến trình (XSharedPreferences)
        │   ├── ui/
        │   │   └── MainActivity.kt        # Giao diện bật/tắt từng hook (Material 3)
        │   └── xposed/
        │       ├── HookModule.kt          # Interface & logger dùng chung
        │       ├── ZeplaoVEntry.kt        # Entry point LSPosed
        │       └── hooks/
        │           ├── ScreenshotBypassHook.kt
        │           ├── CopyBypassHook.kt
        │           ├── ProtocolHookHelper.kt
        │           ├── AntiSeenHook.kt
        │           ├── AntiRecallHook.kt
        │           ├── GhostModeHook.kt
        │           └── AntiTypingHook.kt
        └── res/                           # Layout, strings, arrays (xposed_scope), themes
```

## Yêu cầu môi trường

- **Build:** JDK 17, Android SDK 35, Gradle 8.9+ (hoặc mở trực tiếp bằng Android Studio).
- **Chạy thử:** Thiết bị Android 9 (API 28) trở lên đã root (Magisk / KernelSU) và cài **LSPosed**.

## Hướng dẫn Build

Mở thư mục `ZeplaoV` bằng **Android Studio** để tự động đồng bộ Gradle, hoặc chạy từ dòng lệnh (sau khi cài JDK 17 & Android SDK):

```bash
gradle assembleDebug
```

File APK xuất ra nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

## Cài đặt & Kích hoạt trên LSPosed

1. Cài file `app-debug.apk` lên máy Android.
2. Mở **LSPosed Manager** -> chọn **ZeplaoV** -> bật module và tick phạm vi **Zalo (`com.zing.zalo`)**.
3. Buộc dừng (Force Stop) và mở lại Zalo.
4. Mở ứng dụng **ZeplaoV** để bật/tắt từng tính năng (thay đổi có hiệu lực ngay nhờ `XSharedPreferences.reload()`).

## Cập nhật ClassMap JSON cho phiên bản Zalo của bạn

Vì các class nội bộ của Zalo bị obfuscate và đổi tên theo từng bản cập nhật, **ZeplaoV** cho phép cập nhật bảng ánh xạ trực tiếp bằng JSON mà **không cần build lại APK**:

1. Dùng **JADX** hoặc **APKTool** phân tích file APK Zalo đang cài trên máy thử nghiệm để tìm tên class/method theo các dấu hiệu (`mark_read`, `chat.undo`, `isOnline`, `typing`).
2. Tạo file `.json` (hoặc nhấn **Chỉnh sửa JSON -> Nạp mẫu** ngay trong ứng dụng) theo định dạng sau:

```json
{
  "targetZaloVersion": "26.09.01",
  "antiSeen": [
    {
      "className": "com.zing.zalo.example.ObfuscatedSeenClass",
      "methodName": "a",
      "description": "mark_read dispatcher"
    }
  ],
  "antiRecall": [
    {
      "className": "com.zing.zalo.example.ObfuscatedUndoClass",
      "methodName": "b",
      "description": "chat.undo handler"
    }
  ],
  "ghostMode": [],
  "antiTyping": []
}
```

3. Nhấn **Nhập .json** (hoặc **Lưu** trong hộp thoại chỉnh sửa), sau đó **buộc dừng (Force Stop) và mở lại Zalo** để LSPosed nạp hook mới.

## Lưu ý sử dụng

Dự án phục vụ mục đích học tập và nghiên cứu kỹ thuật Android trên thiết bị và tài khoản thuộc quyền quản lý của bạn. Dự án độc lập, không liên kết với VNG Corporation.
