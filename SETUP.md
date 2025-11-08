# Setup Firebase - QUAN TRỌNG!

App sẽ bị crash nếu chưa setup Firebase đúng cách. Làm theo các bước sau:

## Bước 1: Tạo Firebase Project

1. Truy cập https://console.firebase.google.com/
2. Click **"Add project"** hoặc chọn project có sẵn
3. Nhập tên project (vd: "ProductManagerApp")
4. Tiếp tục và tạo project

## Bước 2: Thêm Android App vào Firebase

1. Trong Firebase Console, click **"Add app"** → chọn **Android**
2. Nhập package name: `com.example.productmanager`
3. Nhập App nickname: `Product Manager App`
4. Click **"Register app"**
5. **Download file `google-services.json`**
6. Copy file vào: `app/google-services.json` (thay thế file cũ)

## Bước 3: Enable Authentication

1. Trong Firebase Console, vào **Authentication**
2. Click **"Get started"**
3. Tab **"Sign-in method"**
4. Enable **"Email/Password"**
5. Click **"Save"**

## Bước 4: Create Firestore Database

1. Trong Firebase Console, vào **Firestore Database**
2. Click **"Create database"**
3. Chọn **"Start in test mode"** (để dev dễ dàng)
4. Chọn location: **asia-southeast1** (Singapore) hoặc gần nhất
5. Click **"Enable"**

### Firestore Rules (Test mode - 30 ngày):
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.time < timestamp.date(2025, 12, 31);
    }
  }
}
```

## Bước 5: Create Storage

1. Trong Firebase Console, vào **Storage**
2. Click **"Get started"**
3. Chọn **"Start in test mode"**
4. Chọn location: **asia-southeast1**
5. Click **"Done"**

### Storage Rules (Test mode):
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.time < timestamp.date(2025, 12, 31);
    }
  }
}
```

## Bước 6: Sync Project

Sau khi thay file `google-services.json`:

1. Trong Android Studio: **File > Sync Project with Gradle Files**
2. Clean project: **Build > Clean Project**
3. Rebuild: **Build > Rebuild Project**

## Bước 7: Run App

1. Connect thiết bị hoặc bật emulator
2. Click **Run** (Shift + F10)
3. App sẽ mở màn hình login

---

## Troubleshooting

### App bị crash ngay khi mở

**Nguyên nhân**: Firebase chưa được setup hoặc google-services.json sai

**Giải pháp**:
1. Kiểm tra file `app/google-services.json` có đúng package `com.example.productmanager`
2. Sync Gradle lại
3. Clean & Rebuild project
4. Kiểm tra Logcat để xem error cụ thể

### Lỗi "FirebaseApp is not initialized"

**Giải pháp**:
- Kiểm tra `google-services.json` đã được copy đúng vị trí
- Sync Gradle
- Rebuild project

### Lỗi đăng ký/đăng nhập

**Giải pháp**:
- Kiểm tra Authentication đã enable Email/Password
- Kiểm tra kết nối Internet

### Không thêm được sản phẩm

**Giải pháp**:
- Kiểm tra Firestore đã được create
- Kiểm tra Storage đã được create
- Kiểm tra permissions trong Firestore/Storage Rules

### Lỗi permission khi chọn file

**Giải pháp**:
- Chấp nhận permissions khi app yêu cầu
- Vào Settings > Apps > Product Manager App > Permissions
- Enable "Files and media" hoặc "Photos and videos"

---

## Kiểm tra setup thành công

Sau khi setup xong, test các chức năng:

1. ✅ Đăng ký tài khoản mới
2. ✅ Đăng nhập
3. ✅ Thêm sản phẩm (không có file)
4. ✅ Thêm sản phẩm có file/hình ảnh
5. ✅ Sửa sản phẩm
6. ✅ Xóa sản phẩm
7. ✅ Đăng xuất

Nếu tất cả đều OK → Setup thành công!

---

## Lưu ý Production

Trước khi deploy production, **BẮT BUỘC** phải update Firestore/Storage Rules:

### Firestore Rules (Production):
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /products/{productId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

### Storage Rules (Production):
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /products/{fileName} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

---

## Contact

Nếu gặp vấn đề không giải quyết được:
1. Check Logcat trong Android Studio
2. Copy error message
3. Google error message hoặc hỏi AI
