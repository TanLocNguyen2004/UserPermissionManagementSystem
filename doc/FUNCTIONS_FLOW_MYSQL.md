# Tong hop chuc nang, luong xu ly va MySQL query

Tai lieu nay duoc tong hop tu code hien tai cua project `userpermission`.

Ung dung dang la Spring MVC + Thymeleaf, khong phai REST JSON API. Cac route `POST`
nhan du lieu dang form submit va co CSRF token. Cac cau SQL ben duoi la MySQL
tuong duong voi Spring Data JPA/Hibernate, query thuc te co the khac alias hoac
cach fetch join.

## 1. Tong quan cau hinh

- Port ung dung: `8081`
- Database: `userpermission_db`
- ORM: Spring Data JPA/Hibernate
- `spring.jpa.hibernate.ddl-auto=none`, nen database/table can ton tai truoc.
- `spring.jpa.show-sql=true`, co the xem SQL Hibernate in ra console khi chay app.

## 2. Bang du lieu chinh

### `users`

Luu tai khoan nguoi dung.

Cot chinh:

- `id`: khoa chinh, auto increment
- `user_id`: ma dang nhap, unique
- `email`: email, unique
- `full_name`: ho ten
- `password`: password da ma hoa BCrypt
- `is_active`: trang thai tai khoan
- `created_at`: thoi diem tao, do database xu ly

### `user_groups`

Luu nhom/role cua nguoi dung.

Cot chinh:

- `id`: khoa chinh, auto increment
- `group_code`: ma nhom, unique, vi du `ROLE_ADMIN`
- `group_name`: ten nhom
- `description`: mo ta

### `user_group_mapping`

Bang trung gian many-to-many giua user va group.

Cot chinh:

- `user_id`: tham chieu `users.id`
- `group_id`: tham chieu `user_groups.id`

### `screens`

Luu danh sach man hinh/chuc nang co the phan quyen.

Cot chinh:

- `id`: khoa chinh, auto increment
- `screen_code`: ma man hinh, unique, vi du `SCREEN_A`
- `screen_name`: ten man hinh
- `description`: mo ta

### `group_permissions`

Luu quyen xem/sua cua tung group tren tung screen.

Cot chinh:

- `group_id`: tham chieu `user_groups.id`
- `screen_id`: tham chieu `screens.id`
- `can_view`: co quyen xem
- `can_edit`: co quyen sua

Khoa chinh gom 2 cot: `(group_id, screen_id)`.

## 3. Query dung chung

### Lay user kem danh sach group

Duoc dung khi dang nhap, load dashboard, load menu, check quyen.

```sql
SELECT u.*, g.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
WHERE u.user_id = ?;
```

### Lay danh sach screen user co quyen xem

```sql
SELECT DISTINCT s.*
FROM group_permissions gp
JOIN screens s ON s.id = gp.screen_id
WHERE gp.group_id IN (?, ?, ...)
  AND gp.can_view = TRUE
ORDER BY s.screen_code ASC;
```

### Check quyen tren 1 screen

```sql
SELECT gp.*
FROM group_permissions gp
JOIN screens s ON s.id = gp.screen_id
WHERE gp.group_id IN (?, ?, ...)
  AND s.screen_code = ?;
```

Code se check trong Java:

- `canView`: chi can mot record co `can_view = true`
- `canEdit`: chi can mot record co `can_edit = true`

### Lay tat ca group theo ma

```sql
SELECT *
FROM user_groups
ORDER BY group_code ASC;
```

### Lay tat ca screen theo ma

```sql
SELECT *
FROM screens
ORDER BY screen_code ASC;
```

## 4. Bao mat va dang nhap

### 4.1. Trang login

Route:

- `GET /login`

Controller:

- `AuthController.login`

Luong xu ly:

1. Neu user da dang nhap thi redirect ve `/dashboard`.
2. Neu chua dang nhap thi tra ve view `auth/login`.

MySQL query:

- Ban than `GET /login` khong can query database.
- Neu request da co authentication hop le, Spring Security co the da load user truoc do.

### 4.2. Xu ly dang nhap

Route:

- `POST /login`

Controller:

- Khong co controller rieng. Spring Security xu ly qua `SecurityConfig`.

Form parameters:

- `userId`
- `password`

Luong xu ly:

1. Spring Security nhan form login.
2. Goi `CustomUserDetailsService.loadUserByUsername(userId)`.
3. Load user kem groups.
4. So sanh password form voi password BCrypt trong database.
5. Neu `is_active = false` thi tai khoan bi disabled.
6. Neu thanh cong thi redirect `/dashboard`.
7. Neu that bai thi redirect `/login?error`.

MySQL query:

```sql
SELECT u.*, g.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
WHERE u.user_id = ?;
```

### 4.3. Dang xuat

Route:

- `POST /logout`

Controller:

- Spring Security xu ly.

Luong xu ly:

1. Xoa session dang nhap.
2. Redirect `/login?logout`.
3. Trang login kiem tra query param `logout`.
4. Neu co `logout`, hien alert thanh cong: `Ban da dang xuat thanh cong.`

MySQL query:

- Khong co query database.

### 4.4. Trang access denied

Route:

- `GET /access-denied`

Controller:

- `AuthController.accessDenied`

Luong xu ly:

1. Set HTTP status `403`.
2. Tra ve view `error/403`.

MySQL query:

- Khong co query rieng.

## 5. Global model cho moi trang da dang nhap

Class:

- `GlobalModelAdvice`

Luong xu ly:

1. Neu request da dang nhap, lay current user.
2. Lay danh sach screen user duoc xem de render menu.
3. Kiem tra user co authority `ROLE_ADMIN` de hien menu admin.

MySQL query:

```sql
SELECT u.*, g.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
WHERE u.user_id = ?;
```

```sql
SELECT DISTINCT s.*
FROM group_permissions gp
JOIN screens s ON s.id = gp.screen_id
WHERE gp.group_id IN (?, ?, ...)
  AND gp.can_view = TRUE
ORDER BY s.screen_code ASC;
```

Ghi chu: cac query nay co the chay tren nhieu trang vi `@ControllerAdvice` them
du lieu chung vao model.

## 6. Dashboard

### 6.1. Redirect trang chu

Route:

- `GET /`

Controller:

- `DashboardController.home`

Luong xu ly:

1. Redirect ve `/dashboard`.

MySQL query:

- Khong co query rieng.

### 6.2. Dashboard

Route:

- `GET /dashboard`

Controller:

- `DashboardController.dashboard`

Luong xu ly:

1. Lay user dang dang nhap theo `authentication.getName()`.
2. Lay danh sach screen user co quyen xem.
3. Tra ve view `dashboard/index`.

MySQL query:

```sql
SELECT u.*, g.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
WHERE u.user_id = ?;
```

```sql
SELECT DISTINCT s.*
FROM group_permissions gp
JOIN screens s ON s.id = gp.screen_id
WHERE gp.group_id IN (?, ?, ...)
  AND gp.can_view = TRUE
ORDER BY s.screen_code ASC;
```

## 7. Quan ly nguoi dung

Tat ca route duoi `/admin/users/**` yeu cau user co role `ROLE_ADMIN`.

### 7.1. Danh sach/tim kiem user

Route:

- `GET /admin/users`
- Query param: `keyword`

Controller:

- `UserController.index`

Luong xu ly:

1. Nhan `keyword`, trim neu co.
2. Tim user theo `user_id`, `email`, `full_name`.
3. Tra ve view `admin/users/index`.

MySQL query:

```sql
SELECT DISTINCT u.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
WHERE ? IS NULL
   OR LOWER(u.user_id) LIKE LOWER(CONCAT('%', ?, '%'))
   OR LOWER(u.email) LIKE LOWER(CONCAT('%', ?, '%'))
   OR LOWER(u.full_name) LIKE LOWER(CONCAT('%', ?, '%'))
ORDER BY u.user_id ASC;
```

Do `@EntityGraph(attributePaths = "groups")`, Hibernate co the fetch them groups:

```sql
SELECT g.*
FROM user_groups g
JOIN user_group_mapping ugm ON ugm.group_id = g.id
WHERE ugm.user_id = ?;
```

### 7.2. Mo form tao user

Route:

- `GET /admin/users/create`

Controller:

- `UserController.createForm`

Luong xu ly:

1. Tao `UserCreateRequest` rong.
2. Load toan bo group de hien checkbox/select.
3. Tra ve view `admin/users/form`.

MySQL query:

```sql
SELECT *
FROM user_groups
ORDER BY group_code ASC;
```

### 7.3. Tao user

Route:

- `POST /admin/users/create`

Controller:

- `UserController.create`

Request model:

- `UserCreateRequest`

Luong xu ly:

1. Validate form bang annotation.
2. Check trung `user_id`.
3. Check trung `email`.
4. Neu loi thi quay lai form va load lai danh sach group.
5. Ma hoa password bang BCrypt.
6. Load danh sach group theo `groupIds`.
7. Insert user.
8. Insert mapping user-group.
9. Redirect `/admin/users`.

MySQL query:

```sql
SELECT COUNT(*)
FROM users
WHERE user_id = ?;
```

```sql
SELECT COUNT(*)
FROM users
WHERE email = ?;
```

```sql
SELECT *
FROM user_groups
WHERE id IN (?, ?, ...);
```

```sql
INSERT INTO users (user_id, email, full_name, password, is_active)
VALUES (?, ?, ?, ?, ?);
```

```sql
INSERT INTO user_group_mapping (user_id, group_id)
VALUES (?, ?);
```

### 7.4. Mo form sua user

Route:

- `GET /admin/users/{id}/edit`

Controller:

- `UserController.editForm`

Luong xu ly:

1. Tim user theo `id`.
2. Chuyen entity sang `UserUpdateRequest`.
3. Lay group hien tai cua user de check trong form.
4. Load toan bo group.
5. Tra ve view `admin/users/form`.

MySQL query:

```sql
SELECT *
FROM users
WHERE id = ?;
```

```sql
SELECT g.*
FROM user_groups g
JOIN user_group_mapping ugm ON ugm.group_id = g.id
WHERE ugm.user_id = ?;
```

```sql
SELECT *
FROM user_groups
ORDER BY group_code ASC;
```

### 7.5. Cap nhat user

Route:

- `POST /admin/users/{id}/edit`

Controller:

- `UserController.update`

Request model:

- `UserUpdateRequest`

Luong xu ly:

1. Validate annotation.
2. Check trung `user_id` voi user khac.
3. Check trung `email` voi user khac.
4. Neu dang sua chinh tai khoan dang login:
   - Khong cho doi `userId`.
   - Khong cho tu tat active.
   - Khong cho tu go `ROLE_ADMIN`.
5. Neu loi thi quay lai form.
6. Tim user theo `id`.
7. Cap nhat `user_id`, `email`, `full_name`, `is_active`.
8. Neu password moi co gia tri thi ma hoa va cap nhat password.
9. Xoa danh sach group cu, load group moi, gan lai.
10. Save user va redirect `/admin/users`.

MySQL query:

```sql
SELECT COUNT(*)
FROM users
WHERE user_id = ?
  AND id <> ?;
```

```sql
SELECT COUNT(*)
FROM users
WHERE email = ?
  AND id <> ?;
```

```sql
SELECT *
FROM users
WHERE id = ?;
```

Khi check tu go `ROLE_ADMIN`:

```sql
SELECT *
FROM user_groups
WHERE group_code = 'ROLE_ADMIN';
```

Load group moi:

```sql
SELECT *
FROM user_groups
WHERE id IN (?, ?, ...);
```

Cap nhat user:

```sql
UPDATE users
SET user_id = ?,
    email = ?,
    full_name = ?,
    password = ?,
    is_active = ?
WHERE id = ?;
```

Neu password khong doi, Hibernate co the khong update cot `password` hoac giu gia
tri cu.

Cap nhat mapping:

```sql
DELETE FROM user_group_mapping
WHERE user_id = ?;
```

```sql
INSERT INTO user_group_mapping (user_id, group_id)
VALUES (?, ?);
```

### 7.6. Xoa user

Route:

- `POST /admin/users/{id}/delete`

Controller:

- `UserController.delete`

Luong xu ly:

1. Check user can xoa co phai user dang dang nhap khong.
2. Neu la user dang dang nhap thi khong cho xoa.
3. Neu khong phai thi xoa user.
4. Redirect `/admin/users`.

MySQL query:

```sql
SELECT *
FROM users
WHERE id = ?;
```

```sql
DELETE FROM user_group_mapping
WHERE user_id = ?;
```

```sql
DELETE FROM users
WHERE id = ?;
```

### 7.7. Bat/tat active user

Route:

- `POST /admin/users/{id}/toggle-active`

Controller:

- `UserController.toggleActive`

Luong xu ly:

1. Check user can toggle co phai user dang dang nhap khong.
2. Neu la user dang dang nhap thi khong cho toggle.
3. Dao nguoc `is_active`.
4. Save user.
5. Redirect `/admin/users`.

MySQL query:

```sql
SELECT *
FROM users
WHERE id = ?;
```

```sql
UPDATE users
SET is_active = ?
WHERE id = ?;
```

## 8. Quan ly nhom

Tat ca route duoi `/admin/groups/**` yeu cau user co role `ROLE_ADMIN`.

### 8.1. Danh sach/tim kiem group

Route:

- `GET /admin/groups`
- Query param: `keyword`

Controller:

- `GroupController.index`

Luong xu ly:

1. Nhan `keyword`, trim neu co.
2. Tim group theo `group_code`, `group_name`, `description`.
3. Tra ve view `admin/groups/index`.

MySQL query:

```sql
SELECT *
FROM user_groups
WHERE ? IS NULL
   OR LOWER(group_code) LIKE LOWER(CONCAT('%', ?, '%'))
   OR LOWER(group_name) LIKE LOWER(CONCAT('%', ?, '%'))
   OR LOWER(description) LIKE LOWER(CONCAT('%', ?, '%'))
ORDER BY group_code ASC;
```

### 8.2. Mo form tao group

Route:

- `GET /admin/groups/create`

Controller:

- `GroupController.createForm`

Luong xu ly:

1. Tao `GroupRequest` rong.
2. Tra ve view `admin/groups/form`.

MySQL query:

- Khong co query rieng.

### 8.3. Tao group

Route:

- `POST /admin/groups/create`

Controller:

- `GroupController.create`

Request model:

- `GroupRequest`

Luong xu ly:

1. Validate annotation:
   - `groupCode` bat buoc, toi da 50 ky tu.
   - `groupCode` phai theo dang `ROLE_...`.
   - `groupName` bat buoc, toi da 100 ky tu.
2. Check trung `group_code`.
3. Insert group.
4. Tao record permission mac dinh cho group moi voi tat ca screen hien co:
   - `can_view = false`
   - `can_edit = false`
5. Redirect `/admin/groups`.

MySQL query:

```sql
SELECT COUNT(*)
FROM user_groups
WHERE group_code = ?;
```

```sql
INSERT INTO user_groups (group_code, group_name, description)
VALUES (?, ?, ?);
```

```sql
SELECT *
FROM screens
ORDER BY screen_code ASC;
```

Voi moi screen:

```sql
SELECT *
FROM group_permissions
WHERE group_id = ?
  AND screen_id = ?;
```

```sql
INSERT INTO group_permissions (group_id, screen_id, can_view, can_edit)
VALUES (?, ?, FALSE, FALSE);
```

### 8.4. Mo form sua group

Route:

- `GET /admin/groups/{id}/edit`

Controller:

- `GroupController.editForm`

Luong xu ly:

1. Tim group theo `id`.
2. Chuyen entity sang `GroupRequest`.
3. Tra ve view `admin/groups/form`.

MySQL query:

```sql
SELECT *
FROM user_groups
WHERE id = ?;
```

### 8.5. Cap nhat group

Route:

- `POST /admin/groups/{id}/edit`

Controller:

- `GroupController.update`

Request model:

- `GroupRequest`

Luong xu ly:

1. Validate annotation.
2. Check trung `group_code` voi group khac.
3. Tim group theo `id`.
4. Cap nhat `group_code`, `group_name`, `description`.
5. Save group va redirect `/admin/groups`.

MySQL query:

```sql
SELECT COUNT(*)
FROM user_groups
WHERE group_code = ?
  AND id <> ?;
```

```sql
SELECT *
FROM user_groups
WHERE id = ?;
```

```sql
UPDATE user_groups
SET group_code = ?,
    group_name = ?,
    description = ?
WHERE id = ?;
```

### 8.6. Xoa group

Route:

- `POST /admin/groups/{id}/delete`

Controller:

- `GroupController.delete`

Luong xu ly:

1. Tim group theo `id`.
2. Xoa group.
3. Do `UserGroup.permissions` co cascade + orphan removal, permissions cua group se
   bi xoa theo.
4. Redirect `/admin/groups`.

MySQL query:

```sql
SELECT *
FROM user_groups
WHERE id = ?;
```

```sql
DELETE FROM group_permissions
WHERE group_id = ?;
```

Neu group dang co user, can xoa mapping hoac database phai co FK `ON DELETE CASCADE`:

```sql
DELETE FROM user_group_mapping
WHERE group_id = ?;
```

```sql
DELETE FROM user_groups
WHERE id = ?;
```

### 8.7. Xem thanh vien cua group

Route:

- `GET /admin/groups/{id}/members`

Controller:

- `GroupController.members`

Luong xu ly:

1. Tim group theo `id`.
2. Lay danh sach user dang thuoc group.
3. Lay danh sach user chua thuoc group de co the them.
4. Tra ve view `admin/groups/members`.

MySQL query:

```sql
SELECT *
FROM user_groups
WHERE id = ?;
```

Lay members:

```sql
SELECT u.*
FROM users u
JOIN user_group_mapping ugm ON ugm.user_id = u.id
WHERE ugm.group_id = ?
ORDER BY u.user_id ASC;
```

Lay tat ca user de loc available users trong Java:

```sql
SELECT DISTINCT u.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
ORDER BY u.user_id ASC;
```

Ghi chu: `getAvailableUsers` hien tai goi lai `getMembers(groupId)` va sau do
load tat ca user roi loc trong Java. Neu du lieu lon, co the toi uu thanh query
`NOT EXISTS`.

Query toi uu tham khao:

```sql
SELECT u.*
FROM users u
WHERE NOT EXISTS (
    SELECT 1
    FROM user_group_mapping ugm
    WHERE ugm.user_id = u.id
      AND ugm.group_id = ?
)
ORDER BY u.user_id ASC;
```

### 8.8. Them user vao group

Route:

- `POST /admin/groups/{id}/members/add`

Controller:

- `GroupController.addMember`

Request param:

- `userId`: id noi bo cua bang `users`, khong phai `users.user_id`.

Luong xu ly:

1. Tim group theo path variable `{id}`.
2. Tim user theo request param `userId`.
3. Them group vao collection `user.groups`.
4. Save user.
5. Redirect ve trang members.

MySQL query:

```sql
SELECT *
FROM user_groups
WHERE id = ?;
```

```sql
SELECT *
FROM users
WHERE id = ?;
```

```sql
INSERT INTO user_group_mapping (user_id, group_id)
VALUES (?, ?);
```

### 8.9. Go user khoi group

Route:

- `POST /admin/groups/{id}/members/{userId}/remove`

Controller:

- `GroupController.removeMember`

Luong xu ly:

1. Tim user theo `{userId}`.
2. Xoa group co id `{id}` khoi collection `user.groups`.
3. Save user.
4. Redirect ve trang members.

MySQL query:

```sql
SELECT *
FROM users
WHERE id = ?;
```

```sql
SELECT g.*
FROM user_groups g
JOIN user_group_mapping ugm ON ugm.group_id = g.id
WHERE ugm.user_id = ?;
```

```sql
DELETE FROM user_group_mapping
WHERE user_id = ?
  AND group_id = ?;
```

## 9. Quan ly man hinh

Tat ca route duoi `/admin/screens/**` yeu cau user co role `ROLE_ADMIN`.

### 9.1. Danh sach/tim kiem screen

Route:

- `GET /admin/screens`
- Query param: `keyword`

Controller:

- `ScreenController.index`

Luong xu ly:

1. Nhan `keyword`, trim neu co.
2. Tim screen theo `screen_code`, `screen_name`, `description`.
3. Tra ve view `admin/screens/index`.

MySQL query:

```sql
SELECT *
FROM screens
WHERE ? IS NULL
   OR LOWER(screen_code) LIKE LOWER(CONCAT('%', ?, '%'))
   OR LOWER(screen_name) LIKE LOWER(CONCAT('%', ?, '%'))
   OR LOWER(description) LIKE LOWER(CONCAT('%', ?, '%'))
ORDER BY screen_code ASC;
```

### 9.2. Mo form tao screen

Route:

- `GET /admin/screens/create`

Controller:

- `ScreenController.createForm`

Luong xu ly:

1. Tao `ScreenRequest` rong.
2. Tra ve view `admin/screens/form`.

MySQL query:

- Khong co query rieng.

### 9.3. Tao screen

Route:

- `POST /admin/screens/create`

Controller:

- `ScreenController.create`

Request model:

- `ScreenRequest`

Luong xu ly:

1. Validate annotation:
   - `screenCode` bat buoc, toi da 50 ky tu.
   - `screenCode` phai theo dang `SCREEN_...`.
   - `screenName` bat buoc, toi da 100 ky tu.
2. Check trung `screen_code`.
3. Insert screen.
4. Tao record permission mac dinh cho screen moi voi tat ca group hien co:
   - `can_view = false`
   - `can_edit = false`
5. Redirect `/admin/screens`.

MySQL query:

```sql
SELECT COUNT(*)
FROM screens
WHERE screen_code = ?;
```

```sql
INSERT INTO screens (screen_code, screen_name, description)
VALUES (?, ?, ?);
```

```sql
SELECT *
FROM user_groups
ORDER BY group_code ASC;
```

Voi moi group:

```sql
SELECT *
FROM group_permissions
WHERE group_id = ?
  AND screen_id = ?;
```

```sql
INSERT INTO group_permissions (group_id, screen_id, can_view, can_edit)
VALUES (?, ?, FALSE, FALSE);
```

### 9.4. Mo form sua screen

Route:

- `GET /admin/screens/{id}/edit`

Controller:

- `ScreenController.editForm`

Luong xu ly:

1. Tim screen theo `id`.
2. Chuyen entity sang `ScreenRequest`.
3. Tra ve view `admin/screens/form`.

MySQL query:

```sql
SELECT *
FROM screens
WHERE id = ?;
```

### 9.5. Cap nhat screen

Route:

- `POST /admin/screens/{id}/edit`

Controller:

- `ScreenController.update`

Request model:

- `ScreenRequest`

Luong xu ly:

1. Validate annotation.
2. Check trung `screen_code` voi screen khac.
3. Tim screen theo `id`.
4. Cap nhat `screen_code`, `screen_name`, `description`.
5. Save screen va redirect `/admin/screens`.

MySQL query:

```sql
SELECT COUNT(*)
FROM screens
WHERE screen_code = ?
  AND id <> ?;
```

```sql
SELECT *
FROM screens
WHERE id = ?;
```

```sql
UPDATE screens
SET screen_code = ?,
    screen_name = ?,
    description = ?
WHERE id = ?;
```

### 9.6. Xoa screen

Route:

- `POST /admin/screens/{id}/delete`

Controller:

- `ScreenController.delete`

Luong xu ly:

1. Tim screen theo `id`.
2. Xoa screen.
3. Do `Screen.permissions` co cascade + orphan removal, permissions cua screen se
   bi xoa theo.
4. Redirect `/admin/screens`.

MySQL query:

```sql
SELECT *
FROM screens
WHERE id = ?;
```

```sql
DELETE FROM group_permissions
WHERE screen_id = ?;
```

```sql
DELETE FROM screens
WHERE id = ?;
```

## 10. Quan ly phan quyen

Tat ca route duoi `/admin/permissions/**` yeu cau user co role `ROLE_ADMIN`.

### 10.1. Xem ma tran phan quyen

Route:

- `GET /admin/permissions`

Controller:

- `PermissionController.index`

Luong xu ly:

1. Load danh sach group.
2. Load danh sach screen.
3. Goi `permissionService.buildUpdateRequest()`.
4. Truoc khi build matrix, dam bao moi cap `(group, screen)` deu co record trong
   `group_permissions`.
5. Load tat ca permission.
6. Tao matrix checkbox `canView`, `canEdit`.
7. Tra ve view `admin/permissions/index`.

MySQL query:

Load group:

```sql
SELECT *
FROM user_groups
ORDER BY group_code ASC;
```

Load screen:

```sql
SELECT *
FROM screens
ORDER BY screen_code ASC;
```

Dam bao du cap group-screen:

```sql
SELECT *
FROM group_permissions
WHERE group_id = ?
  AND screen_id = ?;
```

Neu chua ton tai:

```sql
INSERT INTO group_permissions (group_id, screen_id, can_view, can_edit)
VALUES (?, ?, FALSE, FALSE);
```

Load permission matrix:

```sql
SELECT *
FROM group_permissions;
```

### 10.2. Cap nhat phan quyen

Route:

- `POST /admin/permissions/update`

Controller:

- `PermissionController.update`

Request model:

- `PermissionUpdateRequest`

Luong xu ly:

1. Lap qua tung cell trong matrix.
2. Tim group theo `groupId`.
3. Tim screen theo `screenId`.
4. Tim permission theo `(groupId, screenId)`, neu chua co thi tao moi.
5. Neu `canEdit = true` thi tu dong set `canView = true`.
6. Cap nhat `can_view`, `can_edit`.
7. Save permission.
8. Redirect `/admin/permissions`.

MySQL query voi moi cell:

```sql
SELECT *
FROM user_groups
WHERE id = ?;
```

```sql
SELECT *
FROM screens
WHERE id = ?;
```

```sql
SELECT *
FROM group_permissions
WHERE group_id = ?
  AND screen_id = ?;
```

Neu chua co:

```sql
INSERT INTO group_permissions (group_id, screen_id, can_view, can_edit)
VALUES (?, ?, ?, ?);
```

Neu da co:

```sql
UPDATE group_permissions
SET can_view = ?,
    can_edit = ?
WHERE group_id = ?
  AND screen_id = ?;
```

## 11. Man hinh dong theo quyen

### 11.1. Xem screen theo slug

Route:

- `GET /screen/{slug}`

Controller:

- `StaticScreenController.screenDetail`

Luong xu ly:

1. Chuyen slug thanh `screenCode`.
   - Vi du `screen-a` -> `SCREEN_A`.
2. Tim screen theo `screen_code`.
3. Neu khong tim thay bang code truc tiep, load tat ca screen va so slug trong Java.
4. Check user co `canView` voi screen do khong.
5. Neu khong co quyen thi nem `AccessDeniedException` va ve trang 403.
6. Neu co quyen thi check them `canEdit`.
7. Tra ve view `screens/screen-detail`.

MySQL query:

```sql
SELECT *
FROM screens
WHERE screen_code = ?;
```

Fallback neu khong tim thay:

```sql
SELECT *
FROM screens
ORDER BY screen_code ASC;
```

Check `canView`:

```sql
SELECT u.*, g.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
WHERE u.user_id = ?;
```

```sql
SELECT gp.*
FROM group_permissions gp
JOIN screens s ON s.id = gp.screen_id
WHERE gp.group_id IN (?, ?, ...)
  AND s.screen_code = ?;
```

Check `canEdit` dung lai query permission tuong tu.

## 12. Doi mat khau ca nhan

### 12.1. Mo form doi mat khau

Route:

- `GET /profile/change-password`

Controller:

- `ProfileController.changePasswordForm`

Luong xu ly:

1. Tao `ChangePasswordRequest` rong.
2. Tra ve view `profile/change-password`.

MySQL query:

- Khong co query rieng ngoai cac query chung cua `GlobalModelAdvice`.

### 12.2. Doi mat khau

Route:

- `POST /profile/change-password`

Controller:

- `ProfileController.changePassword`

Request model:

- `ChangePasswordRequest`

Luong xu ly:

1. Validate annotation:
   - Mat khau hien tai bat buoc.
   - Mat khau moi bat buoc, 6-100 ky tu.
   - Xac nhan mat khau bat buoc.
2. Load user dang dang nhap.
3. So sanh mat khau hien tai voi BCrypt hash trong database.
4. Check mat khau moi va xac nhan mat khau khop nhau.
5. Neu loi thi quay lai form.
6. Ma hoa password moi.
7. Update password.
8. Redirect `/profile/change-password`.

MySQL query:

```sql
SELECT u.*, g.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
WHERE u.user_id = ?;
```

```sql
UPDATE users
SET password = ?
WHERE id = ?;
```

## 13. Khoi tao du lieu mac dinh

Class:

- `DataInitializer`

Thoi diem chay:

- Khi app start.

Luong xu ly:

1. Check 4 bang co du lieu chua: `users`, `user_groups`, `screens`,
   `group_permissions`.
2. Neu da co du lieu business thi chi dam bao moi cap group-screen co permission.
3. Neu chua co du lieu:
   - Tao 3 group: `ROLE_HR`, `ROLE_MANAGER`, `ROLE_ADMIN`.
   - Tao 3 screen: `SCREEN_A`, `SCREEN_B`, `SCREEN_C`.
   - Tao user seed va gan group.
   - Tao tat ca cap permission.
   - Gan permission mac dinh cho HR, Manager, Admin.

MySQL query:

Check du lieu:

```sql
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM user_groups;
SELECT COUNT(*) FROM screens;
SELECT COUNT(*) FROM group_permissions;
```

Seed group:

```sql
SELECT *
FROM user_groups
WHERE group_code = ?;
```

```sql
INSERT INTO user_groups (group_code, group_name, description)
VALUES (?, ?, ?);
```

Seed screen:

```sql
SELECT *
FROM screens
WHERE screen_code = ?;
```

```sql
INSERT INTO screens (screen_code, screen_name, description)
VALUES (?, ?, ?);
```

Seed user:

```sql
SELECT u.*, g.*
FROM users u
LEFT JOIN user_group_mapping ugm ON ugm.user_id = u.id
LEFT JOIN user_groups g ON g.id = ugm.group_id
WHERE u.user_id = ?;
```

```sql
INSERT INTO users (user_id, email, full_name, password, is_active)
VALUES (?, ?, ?, ?, TRUE);
```

Gan group cho user:

```sql
INSERT INTO user_group_mapping (user_id, group_id)
VALUES (?, ?);
```

Tao permission mac dinh:

```sql
SELECT *
FROM group_permissions
WHERE group_id = ?
  AND screen_id = ?;
```

```sql
INSERT INTO group_permissions (group_id, screen_id, can_view, can_edit)
VALUES (?, ?, ?, ?);
```

```sql
UPDATE group_permissions
SET can_view = ?,
    can_edit = ?
WHERE group_id = ?
  AND screen_id = ?;
```

## 14. Trang loi

### 14.1. Not found

Class:

- `GlobalExceptionHandler.handleNotFound`

Luong xu ly:

1. Bat `EntityNotFoundException`.
2. Set status `404`.
3. Tra ve view `error/404`.

MySQL query:

- Khong co query trong handler. Query gay loi thuoc ve chuc nang dang goi truoc do.

### 14.2. Access denied

Class:

- `GlobalExceptionHandler.handleAccessDenied`

Luong xu ly:

1. Bat `AccessDeniedException`.
2. Set status `403`.
3. Tra ve view `error/403`.

MySQL query:

- Khong co query trong handler. Query check quyen nam o chuc nang truoc do.

## 15. Cach xem query thuc te khi chay

Trong `application.properties` hien da bat:

```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Khi chay app va thao tac tren browser, console se in SQL tu Hibernate.

Neu muon thay ca parameter binding, co the them logging sau:

```properties
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.orm.jdbc.bind=TRACE
```

Sau do thao tac lai tung chuc nang tren browser, console se hien SQL va gia tri
parameter tuong ung.
