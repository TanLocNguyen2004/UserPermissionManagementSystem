# Cấu trúc dự án

Tài liệu này liệt kê cấu trúc thư mục và các file chính hiện có trong dự án `userpermission`.

Phạm vi liệt kê: mã nguồn, cấu hình, template, static asset và tài liệu trong repository. Các thư mục metadata/build output như `.git/`, `.idea/`, `target/` không được đưa vào danh sách.

## Tổng quan

- Dự án Spring Boot quản lý người dùng, nhóm và phân quyền.
- Mã nguồn Java nằm trong `src/main/java/com/ntloc/userpermission`.
- Template Thymeleaf nằm trong `src/main/resources/templates`.
- CSS tĩnh nằm trong `src/main/resources/static/css`.
- Test nằm trong `src/test/java`.

## Cây thư mục và file

```text
userpermission/
|-- .gitattributes
|-- .gitignore
|-- FUNCTIONS_FLOW_MYSQL.md
|-- HELP.md
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
|-- PROJECT_STRUCTURE.md
|-- .mvn/
|   `-- wrapper/
|       `-- maven-wrapper.properties
|-- src/
|   |-- main/
|   |   |-- java/
|   |   |   `-- com/
|   |   |       `-- ntloc/
|   |   |           `-- userpermission/
|   |   |               |-- UserpermissionApplication.java
|   |   |               |-- config/
|   |   |               |   |-- DataInitializer.java
|   |   |               |   `-- SecurityConfig.java
|   |   |               |-- controller/
|   |   |               |   |-- AuthController.java
|   |   |               |   |-- DashboardController.java
|   |   |               |   |-- GlobalModelAdvice.java
|   |   |               |   |-- GroupController.java
|   |   |               |   |-- PermissionController.java
|   |   |               |   |-- ProfileController.java
|   |   |               |   |-- ScreenController.java
|   |   |               |   |-- StaticScreenController.java
|   |   |               |   `-- UserController.java
|   |   |               |-- dto/
|   |   |               |   |-- ChangePasswordRequest.java
|   |   |               |   |-- GroupRequest.java
|   |   |               |   |-- PermissionUpdateRequest.java
|   |   |               |   |-- ScreenRequest.java
|   |   |               |   |-- UserCreateRequest.java
|   |   |               |   `-- UserUpdateRequest.java
|   |   |               |-- entity/
|   |   |               |   |-- GroupPermission.java
|   |   |               |   |-- GroupPermissionId.java
|   |   |               |   |-- Screen.java
|   |   |               |   |-- User.java
|   |   |               |   `-- UserGroup.java
|   |   |               |-- exception/
|   |   |               |   `-- GlobalExceptionHandler.java
|   |   |               |-- helper/
|   |   |               |   |-- PermissionHelper.java
|   |   |               |   |-- RouteHelper.java
|   |   |               |   `-- SlugHelper.java
|   |   |               |-- repository/
|   |   |               |   |-- GroupPermissionRepository.java
|   |   |               |   |-- ScreenRepository.java
|   |   |               |   |-- UserGroupRepository.java
|   |   |               |   `-- UserRepository.java
|   |   |               `-- service/
|   |   |                   |-- AuthPermissionService.java
|   |   |                   |-- CustomUserDetailsService.java
|   |   |                   |-- GroupService.java
|   |   |                   |-- PermissionService.java
|   |   |                   |-- ScreenService.java
|   |   |                   `-- UserService.java
|   |   `-- resources/
|   |       |-- application.properties
|   |       |-- static/
|   |       |   `-- css/
|   |       |       `-- app.css
|   |       `-- templates/
|   |           |-- admin/
|   |           |   |-- groups/
|   |           |   |   |-- form.html
|   |           |   |   |-- index.html
|   |           |   |   `-- members.html
|   |           |   |-- permissions/
|   |           |   |   `-- index.html
|   |           |   |-- screens/
|   |           |   |   |-- form.html
|   |           |   |   `-- index.html
|   |           |   `-- users/
|   |           |       |-- form.html
|   |           |       `-- index.html
|   |           |-- auth/
|   |           |   `-- login.html
|   |           |-- dashboard/
|   |           |   `-- index.html
|   |           |-- error/
|   |           |   |-- 403.html
|   |           |   `-- 404.html
|   |           |-- fragments/
|   |           |   |-- alert.html
|   |           |   |-- navbar.html
|   |           |   `-- sidebar.html
|   |           |-- layouts/
|   |           |   `-- main.html
|   |           |-- profile/
|   |           |   `-- change-password.html
|   |           `-- screens/
|   |               `-- screen-detail.html
|   `-- test/
|       `-- java/
|           `-- com/
|               `-- ntloc/
|                   `-- userpermission/
|                       `-- UserpermissionApplicationTests.java
```

## Danh sách file theo nhóm

### File cấu hình và tài liệu

- `.gitattributes`
- `.gitignore`
- `FUNCTIONS_FLOW_MYSQL.md`
- `HELP.md`
- `mvnw`
- `mvnw.cmd`
- `pom.xml`
- `.mvn/wrapper/maven-wrapper.properties`

### Mã nguồn Java

- `src/main/java/com/ntloc/userpermission/UserpermissionApplication.java`
- `src/main/java/com/ntloc/userpermission/config/DataInitializer.java`
- `src/main/java/com/ntloc/userpermission/config/SecurityConfig.java`
- `src/main/java/com/ntloc/userpermission/controller/AuthController.java`
- `src/main/java/com/ntloc/userpermission/controller/DashboardController.java`
- `src/main/java/com/ntloc/userpermission/controller/GlobalModelAdvice.java`
- `src/main/java/com/ntloc/userpermission/controller/GroupController.java`
- `src/main/java/com/ntloc/userpermission/controller/PermissionController.java`
- `src/main/java/com/ntloc/userpermission/controller/ProfileController.java`
- `src/main/java/com/ntloc/userpermission/controller/ScreenController.java`
- `src/main/java/com/ntloc/userpermission/controller/StaticScreenController.java`
- `src/main/java/com/ntloc/userpermission/controller/UserController.java`
- `src/main/java/com/ntloc/userpermission/dto/ChangePasswordRequest.java`
- `src/main/java/com/ntloc/userpermission/dto/GroupRequest.java`
- `src/main/java/com/ntloc/userpermission/dto/PermissionUpdateRequest.java`
- `src/main/java/com/ntloc/userpermission/dto/ScreenRequest.java`
- `src/main/java/com/ntloc/userpermission/dto/UserCreateRequest.java`
- `src/main/java/com/ntloc/userpermission/dto/UserUpdateRequest.java`
- `src/main/java/com/ntloc/userpermission/entity/GroupPermission.java`
- `src/main/java/com/ntloc/userpermission/entity/GroupPermissionId.java`
- `src/main/java/com/ntloc/userpermission/entity/Screen.java`
- `src/main/java/com/ntloc/userpermission/entity/User.java`
- `src/main/java/com/ntloc/userpermission/entity/UserGroup.java`
- `src/main/java/com/ntloc/userpermission/exception/GlobalExceptionHandler.java`
- `src/main/java/com/ntloc/userpermission/helper/PermissionHelper.java`
- `src/main/java/com/ntloc/userpermission/helper/RouteHelper.java`
- `src/main/java/com/ntloc/userpermission/helper/SlugHelper.java`
- `src/main/java/com/ntloc/userpermission/repository/GroupPermissionRepository.java`
- `src/main/java/com/ntloc/userpermission/repository/ScreenRepository.java`
- `src/main/java/com/ntloc/userpermission/repository/UserGroupRepository.java`
- `src/main/java/com/ntloc/userpermission/repository/UserRepository.java`
- `src/main/java/com/ntloc/userpermission/service/AuthPermissionService.java`
- `src/main/java/com/ntloc/userpermission/service/CustomUserDetailsService.java`
- `src/main/java/com/ntloc/userpermission/service/GroupService.java`
- `src/main/java/com/ntloc/userpermission/service/PermissionService.java`
- `src/main/java/com/ntloc/userpermission/service/ScreenService.java`
- `src/main/java/com/ntloc/userpermission/service/UserService.java`

### Resources

- `src/main/resources/application.properties`
- `src/main/resources/static/css/app.css`
- `src/main/resources/templates/admin/groups/form.html`
- `src/main/resources/templates/admin/groups/index.html`
- `src/main/resources/templates/admin/groups/members.html`
- `src/main/resources/templates/admin/permissions/index.html`
- `src/main/resources/templates/admin/screens/form.html`
- `src/main/resources/templates/admin/screens/index.html`
- `src/main/resources/templates/admin/users/form.html`
- `src/main/resources/templates/admin/users/index.html`
- `src/main/resources/templates/auth/login.html`
- `src/main/resources/templates/dashboard/index.html`
- `src/main/resources/templates/error/403.html`
- `src/main/resources/templates/error/404.html`
- `src/main/resources/templates/fragments/alert.html`
- `src/main/resources/templates/fragments/navbar.html`
- `src/main/resources/templates/fragments/sidebar.html`
- `src/main/resources/templates/layouts/main.html`
- `src/main/resources/templates/profile/change-password.html`
- `src/main/resources/templates/screens/screen-detail.html`

### Test

- `src/test/java/com/ntloc/userpermission/UserpermissionApplicationTests.java`
