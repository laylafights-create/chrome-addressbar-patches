# Chrome Address Bar Patches (Morphe)

Dự án tạo file `.mpp` (Morphe Patch Package) để tuỳ chỉnh thanh địa chỉ Chrome.

## Patch (menu tuỳ chọn tiếng Việt trong Morphe Manager)
- **Giao diện thanh địa chỉ**: bo góc, khoảng đệm, màu ô nhập và thanh công cụ (sáng/tối). Để trống = mặc định.
- **Bật/tắt Feature Flag**: ép bật/tắt flag Chrome theo tên (ẩn/hiện nút Lens, giọng nói, v.v.).
- **Kích thước thanh địa chỉ**: sửa chiều cao thanh địa chỉ (resource patch, option `heightDp`).

## Build
Yêu cầu JDK 21 và GitHub PAT có quyền `read:packages` trong `~/.gradle/gradle.properties`:

```
gpr.user = <github-username>
gpr.key = <token>
```

Cần thêm Gradle wrapper (chạy `gradle wrapper` hoặc copy từ morphe-patches-template), rồi:

```
./gradlew buildAndroid
# Kết quả: patches/build/libs/patches-1.0.0.mpp
```

## Dùng
Thêm file `.mpp` vào Morphe Manager (hoặc dùng morphe-cli):

```
java -jar morphe-cli.jar patch -p patches/build/libs/patches-1.0.0.mpp chrome.apk
```

## Việc cần làm trước khi build được
1. Tải APK Chrome, mở bằng jadx/apktool.
2. Xác nhận tên dimen chiều cao toolbar trong `res/values/dimens.xml` và cập nhật `TARGET_DIMENS`.
4. Đổi `group`, `author`, `source` trong `patches/build.gradle.kts`.

5. Chạy `tools/tim-tai-nguyen.sh <thư mục apktool>` để lấy tên dimen/color đúng cho các patch giao diện.
6. Với patch Feature Flag: xác nhận fingerprint `isEnabled(String)` bằng jadx.

## Lưu ý: Chrome chính thức đã xoá tên tài nguyên
Ở Chrome bản phát hành, tên dimen/color bị ẩn (log lỗi chỉ thấy `dimen_0x7f080123`), nên dò theo tên như `toolbar_height` không khớp.
- **Kích thước thanh địa chỉ** tự động dò theo giá trị (mặc định các dimen `56dp` → `heightDp`). Có thể nhập ID cụ thể vào option `Tên/ID dimen cần sửa` để chính xác hơn, hoặc tắt `Tự dò theo giá trị`.
- Các option `*Ids` của **Giao diện thanh địa chỉ** nhận ID dạng `0x7f080123`. Lấy ID bằng `tools/tim-tai-nguyen.sh`.
- Log lỗi giờ liệt kê các giá trị dimen phổ biến kèm ID để chọn.

## Đã bỏ patch "Vị trí thanh địa chỉ"
Chrome Android đã có sẵn cài đặt này: Cài đặt → Thanh địa chỉ (hoặc nhấn giữ thanh địa chỉ). Patch cũ dùng fingerprint đoán nên không khớp bản 157 và làm cả quá trình vá thất bại, vì vậy đã gỡ.
Patch **Feature Flag** vẫn là thử nghiệm: chỉ chạy khi bạn nhập flag, và cần fingerprint đúng bản Chrome.
