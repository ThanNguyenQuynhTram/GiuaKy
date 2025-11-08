# Product Manager App - Đề thi giữa kỳ 2025

## Mô tả

Ứng dụng Android quản lý sản phẩm với Firebase Backend, đáp ứng đầy đủ yêu cầu đề thi giữa kỳ.

## Yêu cầu đề thi

### 1. Firebase Database (8.5 điểm)
- ✅ Sử dụng Firebase Firestore
- ✅ Model gồm các trường: `title`, `description`
- ✅ Chức năng CRUD đầy đủ:
  - Thêm sản phẩm
  - Sửa sản phẩm
  - Xóa sản phẩm
  - Hiển thị danh sách sản phẩm

### 2. File Storage (0.5 điểm)
- ✅ Bổ sung trường `file` để lưu file hoặc hình ảnh
- ✅ Upload file lên Firebase Storage
- ✅ Hiển thị file/hình ảnh theo mỗi tiêu đề

### 3. Authentication & Authorization (1.0 điểm)
- ✅ Đăng nhập với Email/Password
- ✅ Đăng ký tài khoản mới
- ✅ Đăng xuất
- ✅ Phân quyền: Chỉ user đã đăng nhập mới truy cập được màn hình chính

## Cấu trúc Project

```
app/
├── src/main/
│   ├── java/com/example/productmanager/
│   │   ├── LoginActivity.kt          # Màn hình đăng nhập/đăng ký
│   │   ├── MainActivity.kt            # Màn hình chính CRUD
│   │   ├── model/
│   │   │   └── Product.kt            # Model: id, title, description, fileUrl
│   │   └── adapter/
│   │       └── ProductAdapter.kt     # RecyclerView Adapter
│   ├── res/
│   │   ├── layout/
│   │   │   ├── activity_login.xml           # Layout đăng nhập
│   │   │   ├── activity_main.xml            # Layout màn hình chính
│   │   │   ├── dialog_add_edit_product.xml  # Dialog thêm/sửa
│   │   │   └── item_product.xml             # Item trong RecyclerView
│   │   └── menu/
│   │       └── main_menu.xml                # Menu đăng xuất
│   └── google-services.json          # Firebase config
└── build.gradle.kts                  # Dependencies
```

## Model Data

```kotlin
data class Product(
    var id: String = "",
    val title: String = "",
    val description: String = "",
    val fileUrl: String = ""
)
```

## Công nghệ sử dụng

- **Language**: Kotlin
- **UI**: XML Layouts với Material Design 3
- **Architecture**: Activity + Adapter pattern
- **Backend**: Firebase
  - Firebase Authentication (Email/Password)
  - Firebase Firestore (Database)
  - Firebase Storage (File storage)
- **Image Loading**: Glide
- **Build System**: Gradle (Kotlin DSL)

## Dependencies

```kotlin
// Firebase
implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
implementation("com.google.firebase:firebase-firestore-ktx")
implementation("com.google.firebase:firebase-storage-ktx")
implementation("com.google.firebase:firebase-auth-ktx")

// Glide for image loading
implementation("com.github.bumptech.glide:glide:4.16.0")

// Material Design
implementation("com.google.android.material:material:1.11.0")
```

## Cài đặt và Chạy

### 1. Yêu cầu
- Android Studio (latest version)
- JDK 8 hoặc cao hơn
- Android SDK (minSdk 24, targetSdk 34)
- Tài khoản Firebase

### 2. Setup Firebase

1. Truy cập [Firebase Console](https://console.firebase.google.com/)
2. Tạo project mới hoặc sử dụng project hiện có
3. Thêm Android app với package name: `com.example.productmanager`
4. Download file `google-services.json` và đặt vào `app/`

#### Cấu hình Firebase Authentication
1. Vào **Authentication** > **Sign-in method**
2. Enable **Email/Password**

#### Cấu hình Firestore Database
1. Vào **Firestore Database** > **Create database**
2. Chọn **Start in test mode** (cho development)
3. Rules (tùy chọn):
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /products/{document} {
      allow read, write: if request.auth != null;
    }
  }
}
```

#### Cấu hình Firebase Storage
1. Vào **Storage** > **Get started**
2. Chọn **Start in test mode**
3. Rules (tùy chọn):
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /products/{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 3. Build và Run

1. Clone repository
```bash
git clone <repository-url>
cd ProductManagerApp
```

2. Mở project trong Android Studio

3. Sync Gradle
```
File > Sync Project with Gradle Files
```

4. Chạy app
```
Run > Run 'app'
```

## Hướng dẫn sử dụng

### Đăng ký tài khoản
1. Mở app lần đầu tiên
2. Nhập email và mật khẩu (tối thiểu 6 ký tự)
3. Nhấn nút **"Đăng Ký"**

### Đăng nhập
1. Nhập email và mật khẩu đã đăng ký
2. Nhấn nút **"Đăng Nhập"**

### Thêm sản phẩm
1. Nhấn nút **FAB** (Floating Action Button) ở góc phải dưới
2. Nhập **Tiêu đề** (bắt buộc)
3. Nhập **Mô tả** (tùy chọn)
4. Nhấn **"Chọn File/Hình Ảnh"** để chọn file từ thiết bị (tùy chọn)
5. Nhấn **"Thêm"**

### Sửa sản phẩm
1. Nhấn nút **Edit** (biểu tượng bút) trên item sản phẩm
2. Chỉnh sửa thông tin
3. Có thể chọn file mới hoặc giữ nguyên file cũ
4. Nhấn **"Cập Nhật"**

### Xóa sản phẩm
1. Nhấn nút **Delete** (biểu tượng thùng rác) trên item sản phẩm
2. Xác nhận xóa

### Đăng xuất
1. Nhấn menu **⋮** ở góc phải trên
2. Chọn **"Đăng Xuất"**
3. Xác nhận đăng xuất

## Tính năng nổi bật

### ✅ Real-time Sync
- Sử dụng `addSnapshotListener` để cập nhật dữ liệu real-time
- Thay đổi trên Firestore sẽ tự động hiển thị trên app

### ✅ File Upload
- Hỗ trợ chọn file/hình ảnh từ thiết bị
- Upload lên Firebase Storage với tên file unique (UUID)
- Tự động xóa file khi xóa sản phẩm

### ✅ Image Preview
- Preview hình ảnh trước khi upload
- Hiển thị hình ảnh trong danh sách sản phẩm
- Sử dụng Glide với placeholder và error handling

### ✅ Authentication
- Kiểm tra đăng nhập khi mở app
- Tự động chuyển hướng nếu chưa đăng nhập
- Logout với xác nhận

### ✅ Material Design
- UI hiện đại với Material Design 3
- Floating Action Button cho thêm sản phẩm
- Card layout cho hiển thị sản phẩm
- Dialog với Material Components

## Firestore Structure

```
products (collection)
├── <auto-generated-id> (document)
│   ├── title: String
│   ├── description: String
│   └── fileUrl: String
├── <auto-generated-id> (document)
│   ├── title: String
│   ├── description: String
│   └── fileUrl: String
...
```

## Firebase Storage Structure

```
products/
├── <uuid>_<filename1>
├── <uuid>_<filename2>
...
```

## Permissions

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
```

## Troubleshooting

### Lỗi build
- Sync Gradle: `File > Sync Project with Gradle Files`
- Clean Build: `Build > Clean Project` sau đó `Build > Rebuild Project`

### Lỗi Firebase
- Kiểm tra `google-services.json` đã đặt đúng vị trí
- Kiểm tra package name trong Firebase Console khớp với app

### Lỗi Authentication
- Kiểm tra Email/Password đã enable trong Firebase Console
- Kiểm tra kết nối Internet

### Lỗi Upload File
- Kiểm tra Firebase Storage đã được setup
- Kiểm tra permissions trong AndroidManifest.xml
- Kiểm tra Storage Rules trong Firebase Console

## Nộp bài

### Yêu cầu nộp
1. ✅ Link GitHub repository (source code)
2. ✅ Link video demo
3. ✅ File JSON database (nếu có)

### Export Firestore Database (JSON)

Để export dữ liệu từ Firestore:

**Cách 1: Sử dụng Firebase Console**
1. Vào Firestore Database
2. Chọn collection `products`
3. Screenshot hoặc copy dữ liệu

**Cách 2: Sử dụng Firebase CLI**
```bash
firebase firestore:export export-folder
```

### Video Demo

Quay video demo các chức năng sau:
1. Đăng ký tài khoản mới
2. Đăng nhập
3. Thêm sản phẩm với file/hình ảnh
4. Sửa sản phẩm
5. Xóa sản phẩm
6. Đăng xuất

## Credits

- Developed for: Đề thi giữa kỳ 2025
- Firebase: Backend services
- Glide: Image loading library
- Material Design: UI components

## License

This project is for educational purposes only.
