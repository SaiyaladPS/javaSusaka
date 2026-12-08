# POS_BCSP6E (`javaSusaka`)

ระบบขายสินค้าหน้าร้าน (**Point of Sale / ໂປຣແກຣມຂາຍເຄື່ອງໜ້າຮ້ານ**) แบบ Desktop Application พัฒนาด้วย **Java Swing** และเชื่อมต่อฐานข้อมูล **MySQL / MariaDB** ออกแบบสำหรับจัดการข้อมูลสินค้า พนักงาน และระบบขายหน้าร้าน

> **หมายเหตุ:** ส่วนติดต่อผู้ใช้ (UI) ทั้งหมดภายในโปรแกรมเป็น**ภาษาลาว** ใช้ฟอนต์ `Lao_Somvang` / `Lao_SomVang` และรองรับการคำนวณยอดขายหลายสกุลเงิน ได้แก่ **กีบ (LAK)**, **บาท (THB)** และ **ดอลลาร์ (USD)**

---

## ฟีเจอร์หลัก (Features)

### ส่วนที่พัฒนาแล้วและพร้อมใช้งาน

- **ระบบเข้าสู่ระบบและกำหนดสิทธิ์ (`Login`, `Main`)**
  - ตรวจสอบชื่อผู้ใช้และรหัสผ่านที่เข้ารหัสด้วย **jBCrypt** (`BCrypt.checkpw`) จากตาราง `employee`
  - ตรวจสอบสิทธิ์การเข้าสู่ระบบแบบ Asynchronous ด้วย `SwingWorker` พร้อมแอนิเมชันสถานะกำลังตรวจสอบ (`ກຳລັງກວດສອບ...`)
  - ช่องกรอกรหัสผ่านรองรับปุ่มแสดง/ซ่อนรหัสผ่าน ปุ่มล้างข้อความ และแจ้งเตือนสถานะ `Caps Lock`
  - แบ่งสิทธิ์การใช้งานตามค่า `status`:
    - **`Admin`**: เข้าถึงเมนูหลักทั้งหมด รวมถึง `ຈັດການຂໍ້ມູນ` (จัดการข้อมูล), `ສັ່ງຊື້-ນໍາເຂົ້າ` (สั่งซื้อ-นำเข้า), และ `ລາຍງານ` (รายงาน)
    - **ผู้ใช้งานทั่วไป (ไม่ใช่ `Admin`)**: ซ่อนเมนูจัดการข้อมูล เมนูสั่งซื้อ-นำเข้า และเมนูรายงานโดยอัตโนมัติ
  - แสดงแถบสถานะ (`txtStatusBar`) ด้านล่างพร้อมรหัสพนักงาน ชื่อ-นามสกุล และวัน-เวลาที่เข้าสู่ระบบ

- **ระบบขายสินค้าหน้าร้านและการชำระเงิน (`PanelSaleProduct`, `DialogPay`)**
  - สแกนหรือป้อนรหัสบาร์โค้ด (`txtBarcode`) เพื่อเพิ่มสินค้าลงตะกร้าขาย (กด `Enter`)
  - แก้ไขจำนวนสินค้าในตารางได้โดยตรง พร้อมตรวจสอบจำนวนคงเหลือในสต็อก (`product.quantity`)
  - เลือกลูกค้าจากฐานข้อมูล (`customer`) และดึงอัตราแลกเปลี่ยนล่าสุดจากตาราง `exchange_rate`
  - คำนวณยอดรวมเป็นเงิน **กีบ (LAK)** พร้อมแปลงเป็น **บาท (THB)** และ **ดอลลาร์ (USD)** อัตโนมัติ และคำนวณเงินทอนแบบเรียลไทม์
  - หน้าต่างรับเงิน (`DialogPay`) พร้อมแป้นตัวเลขบนหน้าจอ ปุ่มธนบัตรด่วน (`10,000` – `500,000` กีบ) ปุ่มรับเงินพอดี (`Exact`) ปุ่มยืนยันการชำระเงิน และรองรับการพิมพ์ใบเสร็จ
  - บันทึกข้อมูลการขายลงตาราง `sales` และ `sales_product` พร้อมตัดสต็อกสินค้าในตาราง `product`

- **การจัดการข้อมูลพื้นฐาน (CRUD + ค้นหาแบบเรียลไทม์)**
  - **ยี่ห้อสินค้า (`PanelBrand`)**: สร้างรหัส `brand_id` อัตโนมัติ, เพิ่ม, แก้ไข, ลบ และค้นหาข้อมูลยี่ห้อสินค้า
  - **ประเภทสินค้า (`PanelCategory`)**: สร้างรหัส `category_id` อัตโนมัติ, เพิ่ม, แก้ไข, ลบ และค้นหาข้อมูลประเภทสินค้า
  - **สินค้า (`PanelProduct`)**: สร้างรหัส/บาร์โค้ดอัตโนมัติ, ผูกข้อมูลยี่ห้อ (`brand`) และประเภทสินค้า (`category`), จัดรูปแบบตัวเลขราคาทุน/ราคาขาย, เพิ่ม, แก้ไข, ลบ และค้นหาข้อมูลสินค้า
  - **พนักงาน (`PanelEmployee`)**: เพิ่ม, แก้ไข, ลบ และค้นหาข้อมูลพนักงาน, อัปโหลดรูปภาพเก็บในฐานข้อมูล (`longblob`), เลือกที่อยู่แบบเชื่อมโยง **แขวง → เมือง → บ้าน** (`provinces` → `districts` → `villages`) และเข้ารหัสรหัสผ่านด้วย `BCrypt`
    > **หมายเหตุ:** ฟอร์ม `PanelEmployee` และเมธอด `jMenuItem4ActionPerformed` ใน `Main.java` ถูกสร้างไว้แล้ว แต่ยังไม่ได้ผูก `ActionListener` เข้ากับเมนู `ຈັດການຂໍ້ມູນພະນັກງານ` (`jMenuItem4`) บนแถบเมนูหลัก

- **การเปลี่ยนธีม (Theme Switcher)**
  - สลับธีมหน้าตาโปรแกรมได้ทันทีจากเมนู `ສີພື້ນຫຼັງ` ระหว่าง `FlatLaf Light`, `FlatLaf Dark`, และ `FlatLaf MacDark`

### ส่วนที่เตรียมไว้ในเมนูและฐานข้อมูล (สำหรับพัฒนาต่อ)

เมนูและตารางฐานข้อมูลบางส่วนถูกจัดเตรียมโครงสร้างไว้แล้วสำหรับขยายฟีเจอร์ในอนาคต ได้แก่:
- จัดการข้อมูลอัตราแลกเปลี่ยน (`exchange_rate`) และผู้จัดจำหน่าย (`supplier`)
- ระบบสั่งซื้อสินค้า (`orders`, `order_detail`) และนำเข้าสินค้า (`import`, `import_detail`)
- ระบบจัดการลูกค้า (`customer`) และหน้าค้นหาสินค้าแยก
- รายงานต่าง ๆ (รายงานการขาย, สินค้าคงเหลือ, สินค้าใกล้หมด, ใบเสร็จรับเงิน, การสั่งซื้อ, การนำเข้า, ลูกค้า, พนักงาน) และโปรไฟล์ผู้ใช้งาน

---

## เทคโนโลยีและไลบรารีที่ใช้ (Tech Stack)

| เทคโนโลยี / ไลบรารี | เวอร์ชัน / ไฟล์อ้างอิง | วัตถุประสงค์ |
| :--- | :--- | :--- |
| **Java SE / JDK** | Java 17 (`javac.source=17`, `javac.target=17`) | ภาษาหลักและ Swing GUI (Apache NetBeans Ant Project) |
| **MySQL / MariaDB** | `mysql-connector-j-9.6.0.jar` | ฐานข้อมูลหลักและ JDBC Driver |
| **FlatLaf** | `flatlaf-3.7.jar` | Look and Feel สมัยใหม่ (Light / Dark / MacDark) |
| **FlatLaf Extras & JSVG** | `flatlaf-extras-3.2.5.jar`, `jsvg-1.3.0.jar` | การโหลดและเรนเดอร์ไอคอน SVG |
| **jBCrypt** | `jbcrypt-0.4.jar` | เข้ารหัสและตรวจสอบรหัสผ่านด้วย BCrypt |
| **AbsoluteLayout** | `${libs.absolutelayout.classpath}` (NetBeans) | จัดเลย์เอาต์แบบกำหนดพิกัดใน `PanelEmployee` |

---

## โครงสร้างโปรเจกต์ (Project Structure)

```text
javaSusaka/
├── build.xml                         # สคริปต์ Build ของ Apache Ant (NetBeans)
├── manifest.mf                       # ไฟล์ Manifest ของ JAR
├── pos_workshop.sql                  # ไฟล์ SQL Dump โครงสร้างและข้อมูลเริ่มต้นของฐานข้อมูล
├── nbproject/                        # ไฟล์ตั้งค่าโปรเจกต์ของ Apache NetBeans
│   ├── project.properties            # กำหนด JDK 17, Main Class (applicationForm.Login) และ Classpath
│   └── project.xml
├── src/
│   ├── applicationForm/              # หน้าต่างและฟอร์ม Swing GUI ทั้งหมด
│   │   ├── Login.java / .form        # หน้าเข้าสู่ระบบ (Main Class)
│   │   ├── Main.java / .form         # หน้าหลักพร้อมเมนูบาร์, Status bar และตัวเปลี่ยนธีม
│   │   ├── PanelHome.java / .form    # หน้าต้อนรับเริ่มต้น
│   │   ├── PanelBrand.java / .form   # หน้าจัดการข้อมูลยี่ห้อสินค้า
│   │   ├── PanelCategory.java / .form# หน้าจัดการข้อมูลประเภทสินค้า
│   │   ├── PanelProduct.java / .form # หน้าจัดการข้อมูลสินค้า
│   │   ├── PanelEmployee.java / .form# หน้าจัดการข้อมูลพนักงานและที่อยู่
│   │   ├── PanelSaleProduct.java / .form # หน้าขายสินค้าหน้าร้าน (POS)
│   │   ├── DialogPay.java / .form    # หน้าต่างชำระเงิน, แป้นตัวเลข และพิมพ์ใบเสร็จ
│   │   └── PasswordTest.java         # ยูทิลิตีสำหรับสร้าง BCrypt hash ของรหัสผ่าน
│   ├── config/
│   │   └── ThemeConfig.java          # ตั้งค่า FlatLaf, ฟอนต์ Lao_Somvang, ข้อความปุ่ม และตาราง
│   ├── includeClass/                 # คลาสช่วย (Helper / Utility classes)
│   │   ├── BrandItem.java            # ดึงชื่อและรหัสยี่ห้อสินค้าจากฐานข้อมูล
│   │   ├── CategoryItem.java         # ดึงชื่อและรหัสประเภทสินค้าจากฐานข้อมูล
│   │   ├── NumberComma.java          # จัดรูปแบบตัวเลขใส่เครื่องหมายจุลภาคและตรวจการป้อนตัวเลข
│   │   ├── SVGImage.java             # คลาสช่วยแสดงผลและทำแอนิเมชัน SVG บน JLabel
│   │   └── TableColumnAligner.java   # จัดตำแหน่งข้อความในคอลัมน์ของ JTable (กลาง/ขวา)
│   ├── mysql_connect/
│   │   ├── MysqlConnect.java         # ตั้งค่าและสร้างการเชื่อมต่อ JDBC ไปยัง MySQL
│   │   └── mysql-connector-j-9.6.0.jar
│   ├── flatLaf_library/              # ไลบรารี FlatLaf, FlatLaf Extras และ JSVG
│   ├── jbcrypt_library/              # ไลบรารี jBCrypt
│   ├── images/                       # ไอคอนและรูปภาพ PNG สำหรับเมนูและปุ่ม
│   └── images_svg/                   # ไอคอน SVG สำหรับหน้าล็อกอินและหน้าชำระเงิน
└── test/                             # โฟลเดอร์สำหรับ Test (ยังไม่มีไฟล์ทดสอบ)
```

---

## โครงสร้างฐานข้อมูล (Database Schema)

ฐานข้อมูลชื่อ `pos_workshop` (นำเข้าจากไฟล์ `pos_workshop.sql`, ชุดอักขระ `utf8mb4_general_ci`) ประกอบด้วย **16 ตาราง** แบ่งตามกลุ่มการใช้งานดังนี้:

- **กลุ่มสินค้า:**
  - `brand` — ข้อมูลยี่ห้อสินค้า (`brand_id`, `brand_name`)
  - `category` — ข้อมูลประเภทสินค้า (`category_id`, `category_name`)
  - `product` — ข้อมูลสินค้า บาร์โค้ด ราคาทุน ราคาขาย และสต็อก (`barcode`, `product_name`, `unit`, `quantity`, `quantity_min`, `cost_price`, `retail_price`, `brand_id`, `category_id`, `status`)
- **กลุ่มการขายและการเงิน:**
  - `sales` — หัวบิลการขาย (`sale_id`, `ex_id`, `cus_id`, `emp_id`, `date_sale`, `subtotal`, `pay`, `money_change`)
  - `sales_product` — รายการสินค้าในบิลขาย (`id`, `sales_id`, `product_id`, `qty`, `price`, `total`)
  - `exchange_rate` — อัตราแลกเปลี่ยนเงินตรา (`id`, `dolar`, `bath`, `ex_date`)
- **กลุ่มการสั่งซื้อและนำเข้าสินค้า:**
  - `supplier` — ข้อมูลผู้จัดจำหน่าย (`sup_id`, `sup_name`, `contract_name`, `email`, `telephone`, `address`)
  - `orders` — ใบสั่งซื้อสินค้า (`order_id`, `supplier_id`, `emp_id`, `order_date`, `status`)
  - `order_detail` — รายละเอียดรายการสั่งซื้อ (`order_de_id`, `product_id`, `order_id`, `quantity`)
  - `import` — ประวัติการนำเข้าสินค้า (`imp_id`, `emp_id`, `order_id`, `imp_date`, `total_price`)
  - `import_detail` — รายละเอียดการนำเข้าสินค้า (`emp_d_id`, `imp_id`, `product_id`, `quantity`, `cost_price`)
- **กลุ่มบุคคล:**
  - `employee` — ข้อมูลพนักงาน บัญชีผู้ใช้ รหัสผ่าน (BCrypt) รูปภาพ และสิทธิ์ (`emp_id`, `emp_name`, `emp_lname`, `gender`, `date_of_b`, `village_id`, `tel`, `start_date`, `picture`, `username`, `password`, `status`)
  - `customer` — ข้อมูลลูกค้า (`cus_id`, `cus_name`, `cus_lname`, `gender`, `address`, `tel`)
- **กลุ่มข้อมูลที่อยู่ (สปป.ลาว):**
  - `provinces` — ข้อมูลแขวง (`provid`, `provname`, `provname_en`, `provlocation`, `counId`)
  - `districts` — ข้อมูลเมือง (`distid`, `distname`, `distname_en`, `distlocation`, `provid`)
  - `villages` — ข้อมูลบ้าน (`vid`, `vname`, `vname_en`, `vlocation`, `distid`)

---

## ความต้องการของระบบและการติดตั้ง (Prerequisites & Getting Started)

### ความต้องการของระบบ
- **Java Development Kit (JDK) 17** ขึ้นไป
- **Apache NetBeans IDE** (แนะนำ เนื่องจากโปรเจกต์ใช้โครงสร้าง NetBeans Ant และไลบรารี `AbsoluteLayout` ของ NetBeans)
- **MySQL** หรือ **MariaDB** (เช่นผ่าน XAMPP, phpMyAdmin หรือ MySQL Server)
- ฟอนต์ **`Lao_Somvang`** ติดตั้งในเครื่อง เพื่อให้ข้อความภาษาลาวแสดงผลได้ถูกต้องสวยงาม

### ขั้นตอนการติดตั้งและรันโปรเจกต์

1. **โคลนโปรเจกต์ (Clone Repository)**
   ```bash
   git clone https://github.com/SaiyaladPS/javaSusaka.git
   cd javaSusaka
   ```

2. **ตั้งค่าฐานข้อมูล MySQL**
   - เปิด MySQL / MariaDB Server (พอร์ต `3306`)
   - สร้างฐานข้อมูลชื่อ `pos_workshop` โดยเลือก Collation เป็น `utf8mb4_general_ci`
   - Import ไฟล์ `pos_workshop.sql` เข้าสู่ฐานข้อมูล `pos_workshop`

3. **ตรวจสอบการตั้งค่าการเชื่อมต่อฐานข้อมูล**
   - เปิดไฟล์ `src/mysql_connect/MysqlConnect.java` เพื่อตรวจสอบค่าเชื่อมต่อ:
     ```java
     String host = "jdbc:mysql://localhost:3306/pos_workshop?useSSL=true&useUnicode=yes&characterEncoding=UTF-8";
     String username = "root";
     String password = "";
     ```
   - แก้ไข `username`, `password` หรือพอร์ตให้ตรงกับเครื่องของคุณ *(หาก MySQL ในเครื่องไม่ได้เปิดใช้งาน SSL แนะนำให้เปลี่ยน `useSSL=true` เป็น `useSSL=false`)*

4. **เปิดและรันโปรเจกต์ใน Apache NetBeans**
   - เปิด Apache NetBeans → **File → Open Project...** → เลือกโฟลเดอร์ `javaSusaka`
   - ตรวจสอบให้แน่ใจว่า Project Platform ใช้ **JDK 17** (โปรเจกต์ตั้งค่า Main Class ไว้ที่ `applicationForm.Login` และ JVM argument `--enable-native-access=ALL-UNNAMED`)
   - คลิกขวาที่โปรเจกต์แล้วเลือก **Clean and Build** จากนั้นกด **Run** (`F6`)

5. **สร้างรหัสผ่าน BCrypt สำหรับพนักงาน (เพิ่มเติม)**
   - รหัสผ่านของพนักงานในตาราง `employee` ถูกจัดเก็บในรูปแบบ BCrypt hash (`varchar(60)`)
   - หากต้องการสร้างหรือรีเซ็ตรหัสผ่านด้วยตนเอง สามารถรันไฟล์ `src/applicationForm/PasswordTest.java` เพื่อสร้างค่า BCrypt hash แล้วนำไปอัปเดตในฐานข้อมูลได้
