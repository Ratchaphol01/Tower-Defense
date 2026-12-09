# Tower Defense
## รายงานโครงงานเกมป้องกันฐานด้วย Java และ JavaFX

| รายการ | ข้อมูลสำหรับกรอกก่อนส่ง |
| --- | --- |
| มหาวิทยาลัย | [ชื่อมหาวิทยาลัย] |
| คณะ | [ชื่อคณะ] |
| ภาควิชา | [ชื่อภาควิชา] |
| รายวิชา | [ชื่อรายวิชาการเขียนโปรแกรมเชิงวัตถุ] |
| รหัสรายวิชา | [รหัสรายวิชา] |
| นักศึกษาคนที่ 1 | [ชื่อ–นามสกุล] · [รหัสนักศึกษา] |
| นักศึกษาคนที่ 2 | [ชื่อ–นามสกุล] · [รหัสนักศึกษา] |
| อาจารย์ผู้สอน | [ชื่ออาจารย์ผู้สอน] |
| ภาคการศึกษา | [ภาคการศึกษา] |
| ปีการศึกษา | [ปีการศึกษา] |

รายงานประกอบการส่งโครงงานระดับปริญญาตรี สาขาการเขียนโปรแกรมเชิงวัตถุ

<!-- page -->
# สารบัญ

<!-- toc -->

| บท | หน้า |
| --- | --- |
| 1. บทนำและวัตถุประสงค์ | 3 |
| 2. เทคโนโลยีที่ใช้ | 3 |
| 3. คู่มือผู้ใช้ | 4 |
| 4. สถาปัตยกรรมและโครงสร้างระบบ | 11 |
| 5. แผนภาพคลาส UML จาก PlantUML Parser | 13 |
| 6. การเขียนโปรแกรมเชิงวัตถุ | 14 |
| 7. ตรรกะและอัลกอริทึม | 17 |
| 8. Thread และ Game Loop | 21 |
| 9. กราฟิก ภาพเคลื่อนไหว และเสียง | 22 |
| 10. การทดสอบและคุณภาพโค้ด | 23 |
| 11. ติดตั้ง สร้าง และเรียกใช้ Runnable JAR | 26 |
| 12. ปัญหาและแนวทางแก้ไข | 27 |
| 13. สรุปผลโครงงาน | 28 |
| 14. เอกสารอ้างอิงและเครดิต | 29 |

<!-- page -->
# 1. บทนำและวัตถุประสงค์

## 1.1 ที่มาและแรงจูงใจ

Tower Defense ให้ผู้เล่นจัดสรรทองและวางฮีโร่เพื่อป้องกันฐาน เหมาะกับการฝึก OOP เพราะศัตรูและฮีโร่มีพฤติกรรมร่วม ในขณะที่แต่ละชนิดใช้สถิติและรูปแบบโจมตีต่างกัน

## 1.2 วัตถุประสงค์

- สร้างเกมที่เล่นได้ครบตั้งแต่วางฮีโร่จนมีผลแพ้ชนะ
- ใช้ inheritance, interface, polymorphism, encapsulation และ abstraction ใน Java
- แยกการคำนวณเกมจากการแสดงภาพและเสียงด้วย JavaFX
- ทดสอบกติกาด้วย JUnit และจัดทำคู่มือกับ JavaDoc

## 1.3 ขอบเขตและภาพรวมเกมที่เสร็จแล้ว

เกมผู้เล่นคนเดียวมีสนามหนึ่งแบบ 18 แท่น ฮีโร่ 3 ชนิด ศัตรู 3 ชนิด และ 5 เวฟ เริ่มด้วยทอง 300 และฐาน 100 HP มีเมนู วิธีเล่น ตั้งเสียง พักเกม และเล่นใหม่

หลักฐานหลักคือซอร์ส 22 ไฟล์ เทสต์ 6 คลาส JavaDoc, JAR, สินทรัพย์ และ README รุ่นก่อนทำความสะอาด


# 2. เทคโนโลยีที่ใช้

*ตาราง 2.1 เครื่องมือ เวอร์ชัน และหลักฐานในโครงงาน*

| เทคโนโลยี | การใช้งานและหลักฐาน |
| --- | --- |
| Java / JDK 25 | Java toolchain 25 จาก build.gradle.kts การตรวจใช้ Microsoft OpenJDK 25.0.4.1 |
| JavaFX 25.0.4 | UI, Scene Graph, AnimationTimer และเสียงผ่าน javafx.controls, javafx.graphics, javafx.media และ javafx.base |
| Gradle 9.2.0 | Wrapper 9.2.0 จาก gradle-wrapper.properties ใช้ Kotlin DSL และปลั๊กอิน OpenJFX 0.1.0 |
| IntelliJ IDEA | .idea/ เชื่อม Gradle และระบุ JDK_25 ไม่พบรุ่น IDE |
| JUnit 5.10.0 | JUnit BOM 5.10.0, Jupiter และ Platform Launcher โดย Gradle เรียก useJUnitPlatform() |
| Git และ GitHub | ติดตามซอร์ส โดย origin ชี้ไปที่ Ratchaphol01/Tower-Defense |
| JavaDoc และแผนภาพระบบ | JavaDoc HTML/PDF อธิบายคลาสและเมธอด ส่วน Graphviz ใช้กับแผนภาพสถาปัตยกรรมและขั้นตอนการทำงาน |

เครื่องมือสร้างรายงานอยู่ใน docs/ แยกจาก dependencies ของเกม

<!-- page -->
# 3. คู่มือผู้ใช้
## 3.1 เปิดเกมและเมนูหลัก

ติดตั้ง JDK 25 ที่ตรงกับสถาปัตยกรรมเครื่อง แล้วเปิด Terminal ในโฟลเดอร์โปรเจกต์ สำหรับ JAR ที่ตรวจในรายงาน ใช้ macOS บน Apple silicon กับ JDK 25 แบบ ARM64 คำสั่งติดตั้งเต็มอยู่บทที่ 11

```sh
java -jar build/libs/towerD-1.0-SNAPSHOT.jar
```

![ภาพ 3.1 เมนูหลักจาก JavaFX ของเกม](report_support/screenshots/menu.jpg)

1. **NEW GAME** เริ่มรอบใหม่และเข้าสนาม
2. **HOW TO PLAY** เปิดหน้าคำอธิบายกฎ
3. **SETTINGS** เปิดตัวเลื่อนเสียงสองประเภท
4. **EXIT** ปิดหน้าต่างจากเมนูหลัก ระหว่างอยู่ในสนามสามารถกลับ **MAIN MENU** จากหน้าพักหรือหน้าผล แล้วเลือก **EXIT** หรือปิดหน้าต่างจากระบบ

ภาพในบทนี้จับจาก Scene ของเกมปัจจุบันบนจอเสมือน ตัวเลขเป็นคำกำกับที่เพิ่มสำหรับรายงาน การตั้งเสียงหรือเร่งเงื่อนไขบางฉากเป็นส่วนของการเก็บภาพประกอบ

<!-- page -->
## 3.2 วิธีเล่นและตัวปรับเสียง

![ภาพ 3.2 หน้าวิธีเล่น](report_support/screenshots/instructions.jpg)

**①** อ่านวิธีวางฮีโร่ อัปเกรด และเริ่มเวฟ  **②** กดปุ่มปิดหรือ Esc เพื่อกลับเมนู

![ภาพ 3.3 การตั้งค่าเสียงจากเมนูหลัก](report_support/screenshots/settings.jpg)

**① Music Volume** ควบคุมเพลงพื้นหลัง  **② Sound Effects Volume** ควบคุมเสียงกดปุ่ม เสียงโจมตี และเสียงเหตุการณ์  **③** ปิดด้วยปุ่มปิดหรือ Esc การเปลี่ยนค่ามีผลทันทีและคงอยู่ระหว่างเมนูกับรอบเล่นในแอปเดียวกัน ภาพเก็บโดยปิดเสียงเอฟเฟกต์

<!-- page -->
## 3.3 อ่านหน้าจอสนาม

![ภาพ 3.4 สนามเมื่อเริ่มรอบใหม่](report_support/screenshots/battlefield.jpg)

1. **BASE HP** เริ่มที่ 100 และลด 10 เมื่อหุ่นยนต์เดินถึงฐาน
2. **GOLD** เริ่มที่ 300 ใช้ซื้อและอัปเกรดฮีโร่ รับเพิ่มเมื่อศัตรูตายก่อนถึงฐาน
3. **WAVE** เริ่มที่ 0/5 แล้วแสดงหมายเลขเวฟที่เริ่มล่าสุด
4. **PAUSE** เปิดเมนูพักเกม
5. **HERO SHOP** เลือก Archer, Gunner หรือ Mage การ์ดที่ราคาเกินทองจะถูกปิดใช้งาน
6. **START WAVE** เริ่มเวฟถัดไปเมื่อพร้อม และกดซ้ำไม่ได้ระหว่างเวฟกำลังทำงาน
7. **แท่นและทางเดิน** ใช้แท่นสี่เหลี่ยมวางฮีโร่ ศัตรูเดินตามถนนจากทางเข้าสีแดงไปยังฐานสีน้ำเงิน

<!-- page -->
## 3.4 ซื้อและวางฮีโร่

![ภาพ 3.5 แท่นว่างที่วางได้](report_support/screenshots/placement-valid.jpg)

**③** เลือกการ์ดในร้านก่อน  **①** เลื่อนตัวชี้มาที่แท่นว่าง สีเขียวกับภาพโปร่งแสงยืนยันว่าวางได้  **②** วงรัศมีแสดงระยะโจมตี คลิกเมาส์ซ้ายเพื่อวางและหักทอง

![ภาพ 3.6 แท่นที่ถูกใช้งานแล้ว](report_support/screenshots/placement-invalid.jpg)

**①** แท่นสีแดงคือแท่นที่วางฮีโร่ที่เลือกไม่ได้  **②** ร้านแสดงตัวเลือกที่กำลังเลือก คลิกแท่นที่มีฮีโร่จะเปิดข้อมูลฮีโร่เดิมโดยไม่หักทอง คลิกพื้นที่สนามนอกแท่นเพื่อยกเลิกการเลือก

<!-- page -->
## 3.5 ความสามารถและการอัปเกรด

![ภาพ 3.7 การตรวจและอัปเกรดฮีโร่](report_support/screenshots/inspection.jpg)

**①** คลิกแท่นที่มีฮีโร่  **②** อ่านเลเวล ความเสียหาย ระยะ และช่วงเวลาโจมตี  **③** กด **UPGRADE** เมื่อทองพอ เลเวล 1 → 2 ใช้ 75 ทอง และเลเวล 2 → 3 ใช้ 150 ทอง แต่ละครั้งเพิ่มความเสียหาย 5 และระยะ 10 ช่วงโจมตีเท่าเดิม เมื่อเลเวล 3 แสดง **MAX LEVEL**

*ตาราง 3.1 ค่าฮีโร่เลเวล 1 ตาม constructor*

| ฮีโร่ | ราคา / ความเสียหาย | ระยะ / ช่วงโจมตี | พฤติกรรม |
| --- | --- | --- | --- |
| Archer | 100 / 10 | 150 / 0.5 วินาที | ยิงเร็ว เป้าหมายเดียว |
| Gunner | 200 / 25 | 120 / 1.5 วินาที | ความเสียหาย 25 ต่อเป้าหมายหลักและแต่ละศัตรูที่เข้าเงื่อนไขในรัศมี 50 รอบเป้าหมาย |
| Mage | 150 / 40 | 180 / 2.0 วินาที | เป้าหมายเดียว ระยะไกลและความเสียหายสูง |

ระยะในรายงานเป็นหน่วยพิกัดแผนที่ HUD แสดงป้าย px ตามที่ UI กำหนด

<!-- page -->
## 3.6 เริ่มเวฟ การต่อสู้ และพักเกม

![ภาพ 3.8 การต่อสู้ระหว่างเวฟ](report_support/screenshots/combat.jpg)

**①** เมื่อกด **START WAVE** หุ่นยนต์ออกจากทางเข้าและเดินตามถนน  **②** ฮีโร่ยิงอัตโนมัติเมื่อคูลดาวน์พร้อมและมีเป้าหมายในระยะ  **③** ปุ่มเริ่มเวฟถูกปิดระหว่างเวฟ เมื่อคิวและสนามว่างจึงเริ่มเวฟถัดไปได้

![ภาพ 3.9 เมนูพักเกม](report_support/screenshots/pause.jpg)

**① RESUME** หรือ Esc กลับเล่น  **② SETTINGS** ปรับเสียงต่อได้จากหน้าพักและกด **BACK** หรือ Esc กลับมาหน้าพัก  **③ RESTART** เริ่มรอบใหม่  **④ MAIN MENU** ออกจากรอบปัจจุบัน เพลงพื้นหลังยังเดินระหว่างพัก

<!-- page -->
## 3.7 ผลชนะ ผลแพ้ และเริ่มรอบใหม่

![ภาพ 3.10 หน้าชนะจากเงื่อนไขเวฟครบในชุดเก็บภาพ](report_support/screenshots/victory.jpg)

**①** ผ่านครบ 5 เวฟและฐานยังมี HP จะแสดง **VICTORY** พร้อมจำนวนเวฟ HP และทอง  **② PLAY AGAIN** เริ่มเกมใหม่  **③ MAIN MENU** กลับเมนู ภาพนี้ใช้ชุดเก็บภาพเร่งการกำจัดศัตรู แล้วให้กติกาของเกมตัดสินผล

![ภาพ 3.11 หน้าแพ้เมื่อปล่อยศัตรูผ่านโดยไม่วางฮีโร่](report_support/screenshots/defeat.jpg)

**①** เมื่อ HP ถึง 0 จะแสดง **DEFEAT** พร้อมเวฟที่ไปถึงและทองคงเหลือ  **② TRY AGAIN** เริ่มใหม่  **③ MAIN MENU** กลับเมนู รอบใหม่สร้างสนามและสถานะใหม่ ส่วนค่าระดับเสียงใช้ร่วมกันในแอปเดิม

<!-- page -->
# 4. สถาปัตยกรรมและโครงสร้างระบบ

![ภาพ 4.1 สถาปัตยกรรมระดับกระบวนการและองค์ประกอบ](report_support/diagrams/architecture.svg)

Launcher ของ runnable JAR แตกโมดูล JavaFX และให้ ProcessBuilder เปิด JVM ลูก สำหรับการรันแบบ Gradle จุดเข้าเป็น Main โดยตรง ในเกม Main ถือ Stage ผ่าน lifecycle และเปลี่ยน root ของ Scene ระหว่าง MainMenu กับ GameScreen โดย GameController ใหม่ถือสถานะของแต่ละรอบ

![ภาพ 4.2 การพึ่งพาระหว่างแพ็กเกจ ลูกศรชี้ไปยังแพ็กเกจที่ถูกใช้](report_support/diagrams/packages.svg)

GameController ตัดสินกติกาและเรียกปรับมุมมอง ส่วน GameScreen ส่ง action กลับไป ตัวควบคุมกับ UI จึงพึ่งพากันโดยตรง ขณะที่ Hero, Enemy, GameMap, WaveManager และ Projectile แยกกติกาหรือข้อมูลการเคลื่อนที่ออกมา ทดสอบได้โดยไม่สร้าง Stage แม้บางคลาสยังใช้ชนิดเรขาคณิตของ JavaFX

<!-- page -->
## 4.1 หน้าที่ของทุกคลาสและชนิดข้อมูลประกอบ

*ตาราง 4.1 หน้าที่ของแพ็กเกจและ production types*

| แพ็กเกจ | คลาสและหน้าที่ตามซอร์ส |
| --- | --- |
| application | Launcher แตกโมดูลและสร้าง JVM ลูก · Main จัด lifecycle, Scene, เมนู และการเปลี่ยนรอบเกม |
| controller | GameController จัดเฟรม สถานะ ทอง การซื้อ การต่อสู้และผลเกม · GameState เก็บสถานะ READY, PLAYING, PAUSED, VICTORY และ DEFEAT |
| interfaces | Damageable กำหนด takeDamage(int) และ isDead() |
| tower | Hero รวมสถิติ เล็ง คูลดาวน์ โจมตีพื้นฐาน และอัปเกรด · Archer ยิงเร็ว · Gunner ยิงกระจาย · Mage โจมตีเดี่ยวระยะไกล |
| enemy | Enemy ใช้ Damageable และรวม HP การเดินและรางวัล · NormalRobot เป็นตัวพื้นฐานเร็วสุด · TankRobot มี HP สูงกว่าและเดินช้าลง · BossRobot เป็นตัวท้ายเวฟ 5 |
| logic | GameMap เก็บพิกัดทางและแท่น · WaveManager จัดคิวและเวลาปล่อย · Projectile คำนวณตำแหน่งภาพวิถี · Projectile.Type ระบุชนิดและเวลาบิน |
| ui | MainMenu สร้างเมนู วิธีเล่นและตัวเลื่อน · GameScreen จัดสนาม HUD ร้าน รับ input และ overlay · GameOverPopup แสดงผลลัพธ์ · SpriteAnimation เปลี่ยน frame และเรียก release cue · ProjectileEffects วาดวิถีและ impact |
| ui (ชนิดซ้อน) | SpriteAnimation.Frame เก็บ viewport และ anchor · ProjectileEffects.Clip เก็บ sheet ชุดเฟรม สเกล และจังหวะ impact |
| utils | AssetLoader ค้น resource และ cache ภาพ · SoundManager จัดเพลงและคลิปเสียง · SoundManager.Effect ผูกเหตุการณ์กับชื่อไฟล์และกลุ่ม combat |

สถานะ READY ใช้ก่อนและระหว่างเวฟ PLAYING ใช้เมื่อเวฟกำลังทำงาน PAUSED เก็บสถานะก่อนพัก VICTORY หรือ DEFEAT หยุดตัวจับเวลา Main ปิดตัวควบคุมเก่าก่อนสร้างตัวใหม่และใช้ SoundManager ตัวเดิมจนปิดแอป

<!-- page -->
<!-- landscape -->
# 5. แผนภาพคลาส UML จาก PlantUML Parser

บทนี้เว้นพื้นที่สำหรับไฟล์ที่ export จาก PlantUML Parser ใน IntelliJ IDEA โดยใช้ซอร์ส Java ปัจจุบันเป็นต้นทาง เมื่อมีไฟล์พร้อม ให้วางในโฟลเดอร์ตามตาราง เลือก SVG หากทำได้เพื่อให้ชื่อคลาส สมาชิก และเส้นความสัมพันธ์อ่านได้เมื่อขยาย

*ตาราง 5.1 รายการไฟล์ export ที่รอเพิ่มในรายงาน*

| แผนภาพ | โฟลเดอร์ปลายทาง | สถานะ |
| --- | --- | --- |
| Overall Class Diagram | docs/uml/01_Overall/ | รอไฟล์ export |
| Hero and Enemy Class Diagram | docs/uml/02_Hero_Enemy/ | รอไฟล์ export |
| Core Game Logic Class Diagram | docs/uml/03_Core_Logic/ | รอไฟล์ export |
| UI and Animation Class Diagram | docs/uml/04_UI_Animation/ | รอไฟล์ export |
| Application and Resource Management Class Diagram | docs/uml/05_Application_Resources/ | รอไฟล์ export |

## 5.1 ความสัมพันธ์ที่ตรวจจากซอร์ส Java

**Inheritance และ Interface** Archer, Gunner และ Mage สืบทอด Hero ส่วน NormalRobot, TankRobot และ BossRobot สืบทอด Enemy ซึ่ง implements Damageable ดูโค้ดและคำอธิบายการเรียก super() และ override ในบท 6

**Association** GameController เก็บ GameMap, WaveManager, GameScreen และรายการ Enemy, Hero, Projectile ไว้ใน field Main เก็บตัวควบคุม เมนู และ SoundManager ส่วน GameScreen เก็บ ProjectileEffects และเชื่อม Hero กับ SpriteAnimation ผ่าน map

**Dependency** Hero ใช้ Enemy เป็นพารามิเตอร์และค่าคืนในการเลือกเป้าหมาย WaveManager สร้างหุ่นทั้งสามชนิด และ Launcher เรียก Main ใน JVM ลูกผ่าน ProcessBuilder

<!-- page -->
# 6. การเขียนโปรแกรมเชิงวัตถุ
## 6.1 Inheritance

*ซอร์ส [src/main/java/tower/Archer.java บรรทัด 7–20](../src/main/java/tower/Archer.java#L7) · บรรทัดเน้น 7,18*

<!-- highlight: 7,18 -->
```java
   7 | public class Archer extends Hero {
   9 |     private static final int COST = 100;
  17 |     public Archer(double x, double y) {
  18 |         super(x, y, 10, 150, 0.5, COST);
  19 |     }
  20 | }
```
*ซอร์ส [src/main/java/enemy/TankRobot.java บรรทัด 10–19](../src/main/java/enemy/TankRobot.java#L10) · บรรทัดเน้น 10,17*

<!-- highlight: 10,17 -->
```java
  10 | public class TankRobot extends Enemy {
  16 |     public TankRobot(GameMap gameMap) {
  17 |         super(gameMap, 150, 45, 30);
  18 |     }
  19 | }
```

1. Archer ประกาศ extends Hero และ constructor ส่งพิกัด ความเสียหาย ระยะ ช่วงโจมตี และราคาให้ super() จากนั้นใช้ findTarget(), updateCooldown() และ attack() ที่สืบทอดมา Gunner และ Mage ใช้โครงเดียวกันโดยต่างพารามิเตอร์ และ Gunner override attack()
2. TankRobot ส่ง GameMap, HP 150, ความเร็ว 45 และรางวัล 30 เข้า super() ส่วน Enemy เริ่มที่ waypoint แรก ตั้ง HP และเดินผ่าน move() ด้วยกติกาเดียวกับ NormalRobot และ BossRobot
3. การส่งความต่างผ่าน constructor ทำให้การแก้กติกาคูลดาวน์หรือการเดินมีจุดเดียว และยังคงแสดงค่าตั้งต้นของแต่ละชนิดในคลาสย่อยชัดเจน

## 6.2 Interface

*ซอร์ส [src/main/java/interfaces/Damageable.java บรรทัด 8–22](../src/main/java/interfaces/Damageable.java#L8) · บรรทัดเน้น 14,21*

<!-- highlight: 14,21 -->
```java
   8 | public interface Damageable {
  14 |     void takeDamage(int damage);
  21 |     boolean isDead();
  22 | }
```
*ซอร์ส [src/main/java/enemy/Enemy.java บรรทัด 97–112](../src/main/java/enemy/Enemy.java#L97) · บรรทัดเน้น 99,101,110,111*

<!-- highlight: 99,101,110,111 -->
```java
  98 |     @Override
  99 |     public void takeDamage(int damage) {
 100 |         if (damage > 0) {
 101 |             setHp(hp - damage);
 102 |         }
 103 |     }
 110 |     private void setHp(int hp) {
 111 |         this.hp = Math.max(0, Math.min(hp, maxHp));
 112 |     }
```

Damageable กำหนดคำสั่งให้รับความเสียหายและตรวจว่าตายแล้ว Enemy implements และคลาสหุ่นยนต์ทั้งสามได้ contract ผ่าน Enemy ขั้นแรก takeDamage() รับเฉพาะค่าบวก ขั้นต่อมา setHp() จำกัดค่าในช่วง 0 ถึง maxHp แล้ว isDead() ตรวจ HP เท่ากับศูนย์ การประกาศ interface ทำให้เทสต์เรียกผ่าน Damageable ได้ แต่ Hero.attack() และ GameController ยังใช้ Enemy โดยตรงเพื่ออ่านพิกัด สถานะถึงฐาน และรางวัล จึงยังใช้ Damageable ชนิดอื่นแทน Enemy ในระบบต่อสู้ไม่ได้

<!-- page -->
## 6.3 Polymorphism และ Dynamic Dispatch

*ซอร์ส [src/main/java/controller/GameController.java บรรทัด 415–429](../src/main/java/controller/GameController.java#L415) · บรรทัดเน้น 416,421,425,426*

<!-- highlight: 416,421,425,426 -->
```java
 415 |     private void attackWithTowers(double deltaTime) {
 416 |         for (Hero tower : towers) {
 417 |             tower.updateCooldown(deltaTime);
 418 |             if (!tower.canAttack()) {
 419 |                 continue;
 420 |             }
 421 |             Enemy target = tower.findTarget(enemies);
 422 |             if (target == null) {
 423 |                 continue;
 424 |             }
 425 |             tower.attack(target, enemies);
 426 |             tower.resetCooldown();
 427 |             // Keep the impact at the position where combat applied the hit.
 428 |             Point2D impactPosition = new Point2D(target.getX(), target.getY());
 429 |             gameScreen.playHeroAttack(tower, impactPosition, this::launchProjectile);
```
*ซอร์ส [src/main/java/tower/Gunner.java บรรทัด 35–48](../src/main/java/tower/Gunner.java#L35) · บรรทัดเน้น 35,37,39,44,45*

<!-- highlight: 35,37,39,44,45 -->
```java
  35 |     @Override
  36 |     public void attack(Enemy target, List<Enemy> enemies) {
  37 |         super.attack(target, enemies);
  38 |         for (Enemy enemy : enemies) {
  39 |             if (enemy == target || enemy.isDead() || enemy.hasReachedBase()) {
  40 |                 continue;
  41 |             }
  43 |             double distance = Math.hypot(enemy.getX() - target.getX(), enemy.getY() - target.getY());
  44 |             if (distance <= SPLASH_RADIUS) {
  45 |                 enemy.takeDamage(getDamage());
  46 |             }
  47 |         }
  48 |     }
```

1. GameController เก็บ Archer, Gunner และ Mage ใน ArrayList<Hero> แล้ววนด้วยตัวแปรประกาศเป็น Hero
2. เมธอดเลือกเป้าหมายและตรวจคูลดาวน์ใช้ร่วมกัน เมื่อเรียก tower.attack() JVM เลือก implementation ตามชนิดวัตถุจริง Archer และ Mage สืบทอด Hero.attack() ตรง ๆ
3. Gunner เรียก super.attack() หนึ่งครั้งกับเป้าหมายหลัก แล้ววน Enemy อื่นที่ยังมีชีวิตและยังไม่ถึงฐาน วัดระยะจากจุดของเป้าหมายหลัก และให้ damage เท่ากันในรัศมี 50
4. ArrayList<Enemy> และคิว WaveManager รับ NormalRobot, TankRobot และ BossRobot ด้วยชนิดแม่ ทำให้กติกาเดินและรับความเสียหายใช้ผ่าน API เดียวกัน ส่วน GameScreen ใช้ instanceof แยกชนิดภาพกับกระสุน จึงยังต้องแก้ mapping ของ UI เมื่อเพิ่มชนิดใหม่

<!-- page -->
## 6.4 Encapsulation และ Access Modifiers

*ซอร์ส [src/main/java/logic/GameMap.java บรรทัด 99–112](../src/main/java/logic/GameMap.java#L99) · บรรทัดเน้น 102,111*

<!-- highlight: 102,111 -->
```java
 101 |     public ArrayList<Point2D> getWaypoints() {
 102 |         return new ArrayList<>(waypoints);
 103 |     }
 110 |     public ArrayList<Rectangle2D> getTowerPlatforms() {
 111 |         return new ArrayList<>(towerPlatforms);
 112 |     }
```
*ซอร์ส [src/main/java/logic/GameMap.java บรรทัด 140–158](../src/main/java/logic/GameMap.java#L140) · บรรทัดเน้น 141,142,152,156*

<!-- highlight: 141,142,152,156 -->
```java
 140 |     public boolean canPlaceTower(int positionIndex) {
 141 |         return positionIndex >= 0 && positionIndex < occupiedPositions.length
 142 |                 && !occupiedPositions[positionIndex];
 143 |     }
 151 |     public boolean occupyTowerPosition(int positionIndex) {
 152 |         if (!canPlaceTower(positionIndex)) {
 153 |             return false;
 154 |         }
 156 |         occupiedPositions[positionIndex] = true;
 157 |         return true;
 158 |     }
```

- private ใช้กับข้อมูลที่ต้องรักษาเงื่อนไข เช่น occupiedPositions ใน GameMap และ hp กับ setHp() ใน Enemy การเปิดอ่านผ่าน getHp() ไม่เปิดให้ผู้เรียกตั้ง HP เอง
- protected ใช้กับ Hero() และ Enemy() ให้คลาสย่อยส่งค่าตั้งต้นผ่าน super() โดยยังคงขั้นตอนกำหนดสถานะในคลาสแม่
- public ใช้กับสัญญาที่ส่วนอื่นต้องใช้ เช่น getWaypoints(), takeDamage() และ placeTower() ขณะที่เมธอด update() ใน GameController ใช้ package-private และเทสต์อยู่แพ็กเกจเดียวกัน
- getWaypoints() และ getTowerPlatforms() คืนรายการใหม่ การล้างรายการที่ได้รับจึงไม่ลบข้อมูลบนแผนที่ การจองแท่นต้องผ่าน occupyTowerPosition() ซึ่งตรวจ index และสถานะก่อนตั้งค่า ส่วน Hero.setPosition() เป็น public final เพื่อคงวิธีตั้งพิกัดแบบเดียวกัน

## 6.5 Abstraction

*ซอร์ส [src/main/java/tower/Hero.java บรรทัด 48–55](../src/main/java/tower/Hero.java#L48) · บรรทัดเน้น 48,49*

<!-- highlight: 48,49 -->
```java
  48 |     protected Hero(double x, double y, int damage, double range, double attackInterval, int cost) {
  49 |         setPosition(x, y);
  50 |         this.damage = damage;
  51 |         this.range = range;
  52 |         this.attackInterval = attackInterval;
  53 |         this.cost = cost;
  54 |     }
```
*ซอร์ส [src/main/java/enemy/Enemy.java บรรทัด 43–54](../src/main/java/enemy/Enemy.java#L43) · บรรทัดเน้น 43,47,49,53*

<!-- highlight: 43,47,49,53 -->
```java
  43 |     protected Enemy(GameMap gameMap, int maxHp, double speed, int reward) {
  44 |         this.maxHp = maxHp;
  47 |         setHp(maxHp);
  49 |         waypoints = gameMap.getWaypoints();
  50 |         Point2D spawn = waypoints.get(0);
  53 |         currentWaypoint = 1;
  54 |     }
```

Hero และ Enemy เป็น abstract class ที่สร้างโดยตรงไม่ได้ แต่ประกาศพฤติกรรมร่วมในรูปเมธอดที่มี implementation เช่น Hero.findTarget() และ Enemy.move() ทั้งสองไม่มี abstract method ตัว construct ของคลาสย่อยจึงกำหนดความแตกต่างของชนิดและใช้วิธีเริ่มสถานะเดียวกัน ระบบไม่ต้องทำซ้ำค่าพิกัด การเริ่มระดับ หรือขั้นตอนเริ่มเดิน

<!-- page -->
# 7. ตรรกะและอัลกอริทึม
## 7.1 ตรวจแท่น ซื้อฮีโร่ และจัดการทอง

![ภาพ 7.1 เส้นทางการตรวจและซื้อฮีโร่](report_support/diagrams/placement-flow.svg)

*ซอร์ส [src/main/java/controller/GameController.java บรรทัด 256–268](../src/main/java/controller/GameController.java#L256) · บรรทัดเน้น 257,261,265*

<!-- highlight: 257,261,265 -->
```java
 256 |     public boolean placeTower(int padIndex, Hero tower) {
 257 |         if (!canPlaceTower(padIndex, tower) || !gameMap.occupyTowerPosition(padIndex)) {
 258 |             return false;
 259 |         }
 261 |         Point2D position = gameMap.getTowerPosition(padIndex);
 262 |         tower.setPosition(position.getX(), position.getY());
 263 |         towers.add(tower);
 264 |         gameScreen.addTower(tower);
 265 |         changeGold(-tower.getCost());
 266 |         sound.playEffect(Effect.HERO_DEPLOY);
 267 |         return true;
 268 |     }
```

1. GameMap แปลงพิกัดภาพต้นฉบับด้วย 1232/2752 เก็บขอบแท่นและจุดกึ่งกลางด้วย index เดียวกัน และใช้ occupiedPositions ทำเครื่องหมายแท่นที่จองแล้ว
2. canPlaceTower() ต้องอยู่ใน READY หรือ PLAYING ไม่ปิดรอบ ฮีโร่ไม่เป็น null ไม่อยู่ในรายการเดิม ทองไม่น้อยกว่าราคา และ index ของแท่นว่างถูกต้อง หากล้มเหลว placeTower() คืน false ก่อนหักทอง
3. เมื่อจองได้แล้ว ย้ายฮีโร่ไปที่กึ่งกลาง เพิ่มในรายการและเพิ่ม sprite จึงหักทองผ่าน changeGold() และเล่นเสียงวาง เมธอดเดียวกันใช้เพิ่มทองจากการกำจัดศัตรูและอัปเดต HUD

## 7.2 อัปเกรด

```text
if canPlay and hero is deployed and level < 3 and gold >= level * 75:
    cost = level * 75
    level += 1; damage += 5; range += 10
    gold -= cost; refresh UI; play upgrade effect
```

GameController.java 277–303 และ Hero.java 126–150 แยกการจ่ายทองออกจากการเปลี่ยนค่าสถิติ ต้นทุนถัดไปจึงคำนวณจากระดับที่เพิ่มแล้ว แต่จำนวนที่หักใช้ระดับก่อนอัปเกรด

<!-- page -->
## 7.3 การเดินตาม Waypoint และการปล่อยเวฟ

*ซอร์ส [src/main/java/enemy/Enemy.java บรรทัด 63–91](../src/main/java/enemy/Enemy.java#L63) · บรรทัดเน้น 64,68,73,79,85*

<!-- highlight: 64,68,73,79,85 -->
```java
  63 |     public void move(double deltaTime) {
  64 |         if (!Double.isFinite(deltaTime) || deltaTime <= 0 || isDead() || reachedBase) {
  65 |             return;
  66 |         }
  68 |         double distanceRemaining = speed * deltaTime;
  69 |         while (distanceRemaining > 0 && !reachedBase) {
  70 |             Point2D target = waypoints.get(currentWaypoint);
  71 |             double distanceToTarget = target.distance(x, y);
  73 |             if (distanceRemaining >= distanceToTarget) {
  74 |                 x = target.getX();
  75 |                 y = target.getY();
  76 |                 distanceRemaining -= distanceToTarget;
  78 |                 if (currentWaypoint == waypoints.size() - 1) {
  79 |                     reachedBase = true;
  80 |                 } else {
  81 |                     currentWaypoint++;
  82 |                 }
  83 |             } else {
  84 |                 double fraction = distanceRemaining / distanceToTarget;
  85 |                 x += (target.getX() - x) * fraction;
  86 |                 y += (target.getY() - y) * fraction;
  87 |                 break;
  88 |             }
  89 |         }
  90 |     }
```

Enemy.move() คูณ speed กับเวลาเพื่อตั้งระยะที่เดินได้ ถ้าไปถึง waypoint ให้หักระยะแล้วพิจารณาช่วงถัดไปในเฟรมเดียว ถ้าเดินไม่ถึง ให้เลื่อนไปตามสัดส่วนของเวกเตอร์ ถ้าถึงจุดสุดท้ายให้ตั้ง reachedBase ศัตรูที่ตาย ถึงฐานแล้ว หรือได้รับเวลาไม่เป็นจำนวนบวกแบบ finite จะไม่ขยับ

*ตาราง 7.1 คิวศัตรูตามลำดับใน WaveManager*

| เวฟ | NormalRobot | TankRobot | BossRobot | รวม |
| --- | --- | --- | --- | --- |
| 1 | 8 | 0 | 0 | 8 |
| 2 | 12 | 2 | 0 | 14 |
| 3 | 15 | 5 | 0 | 20 |
| 4 | 20 | 8 | 0 | 28 |
| 5 | 15 | 10 | 1 | 26 |

WaveManager.startNextWave() จัดคิว Normal → Tank → Boss และตั้งตัวจับเวลา 0.8 ทำให้ update(0) ครั้งแรกปล่อยได้ทันที หลังปล่อยรีเซ็ตเวลาเป็น 0 และปล่อยได้อย่างมากหนึ่งตัวต่อการเรียก ไม่ชดเชยเฟรมยาวด้วยการปล่อยหลายตัว คิวและจำนวนศัตรูในสนามต้องว่างพร้อมกันจึงถือว่าจบเวฟ

<!-- page -->
## 7.4 เลือกเป้าหมาย คูลดาวน์ และความเสียหาย

![ภาพ 7.2 การโจมตีในหนึ่งเฟรมและการแสดงผลตามมา](report_support/diagrams/combat-flow.svg)

*ซอร์ส [src/main/java/tower/Hero.java บรรทัด 62–79](../src/main/java/tower/Hero.java#L62) · บรรทัดเน้น 63,74,75,76*

<!-- highlight: 63,74,75,76 -->
```java
  62 |     public boolean isInRange(Enemy enemy) {
  63 |         return Math.hypot(enemy.getX() - x, enemy.getY() - y) <= range;
  64 |     }
  73 |     public Enemy findTarget(List<Enemy> enemies) {
  74 |         for (Enemy enemy : enemies) {
  75 |             if (!enemy.isDead() && !enemy.hasReachedBase() && isInRange(enemy)) {
  76 |                 return enemy;
  77 |             }
  78 |         }
  79 |         return null;
```

1. ลดคูลดาวน์ด้วยเวลาบวกที่เป็น finite จนเหลืออย่างต่ำ 0 และเดินต่อเมื่อพร้อม ถ้าไม่มีเป้าหมาย คูลดาวน์ยังอยู่ที่ 0
2. ใช้ Math.hypot(dx, dy) เป็นระยะยุคลิด เป้าหมายที่มีระยะเท่าขอบเขตยังโจมตีได้ เลือกตัวแรกตามลำดับรายการที่ยังมีชีวิตและไม่ถึงฐาน
3. Hero.attack() ลด HP ตัวที่เลือกทันที ส่วน Gunner เพิ่ม splash จากระยะไปยังเป้าหมายหลักและข้ามเป้าหมายหลักในรอบที่ตรวจศัตรูรอง
4. controller รีเซ็ตคูลดาวน์เท่าช่วงโจมตีและบันทึกตำแหน่งเป้าหมายเพื่อเล่นภาพ เมื่อกระสุนภาพไปถึงไม่เรียก takeDamage() เพิ่ม

```text
for each deployed hero:
    reduce cooldown by dt, down to zero
    if ready and the first eligible enemy is found:
        apply the attack now; reset cooldown
        play attack sprite; launch a visual shot at its release cue
```

<!-- page -->
## 7.5 รางวัล ความเสียหายฐาน และการตัดสินผล

![ภาพ 7.3 การจัดเวฟและตัดสินผลรอบ](report_support/diagrams/wave-flow.svg)

*ซอร์ส [src/main/java/controller/GameController.java บรรทัด 475–496](../src/main/java/controller/GameController.java#L475) · บรรทัดเน้น 477,479,483,484,485,490,494*

<!-- highlight: 477,479,483,484,485,490,494 -->
```java
 475 |     private void removeFinishedEnemies() {
 476 |         int rewards = 0;
 477 |         for (int i = enemies.size() - 1; i >= 0; i--) {
 478 |             Enemy enemy = enemies.get(i);
 479 |             if (enemy.hasReachedBase()) {
 480 |                 if (baseHp > 0) {
 481 |                     sound.playEffect(Effect.BASE_HIT);
 482 |                 }
 483 |                 baseHp = Math.max(0, baseHp - BASE_HIT_DAMAGE);
 484 |             } else if (enemy.isDead()) {
 485 |                 rewards += enemy.getReward();
 486 |                 sound.playEffect(Effect.ENEMY_DEATH);
 487 |             } else {
 488 |                 continue;
 489 |             }
 490 |             enemies.remove(i);
 491 |             gameScreen.removeEnemy(i, enemy);
 492 |         }
 493 |         if (rewards > 0) {
 494 |             changeGold(rewards);
 495 |         }
 496 |     }
```

1. removeFinishedEnemies() วนถอยหลังเพื่อเอารายการออกโดยคง index ของข้อมูลกับ node ของ UI ให้ตรงกัน
2. ถ้า reachedBase เป็นจริง ให้หักฐาน 10 โดยจำกัดต่ำสุด 0 กรณีนี้มาก่อนการตรวจ isDead() จึงไม่ให้รางวัลศัตรูที่หลุดเข้าไป ถ้าตายก่อนถึงฐาน ให้สะสมรางวัลแล้วเพิ่มทองครั้งเดียวหลังวนจบ
3. checkWaveOutcome() ตรวจฐาน 0 ก่อนและยกเลิกคิวเมื่อแพ้ ถ้าฐานยังรอดและเคลียร์เวฟ 5 จะชนะ เวฟก่อนหน้ากลับ READY จากนั้นผู้เล่นเป็นผู้กดเริ่มเวฟถัดไป
4. endGame() หยุด timer และเพลง เล่นเสียงผลเกม ล้าง projectile ในระบบ และให้ GameScreen เปิด overlay พร้อมปุ่มเล่นใหม่หรือกลับเมนู

<!-- page -->
# 8. Thread และ Game Loop

![ภาพ 8.1 ลำดับงานหนึ่งเฟรมของ GameController](report_support/diagrams/game-loop.svg)

*ซอร์ส [src/main/java/controller/GameController.java บรรทัด 112–120](../src/main/java/controller/GameController.java#L112) · บรรทัดเน้น 113,116,118,119*

<!-- highlight: 113,116,118,119 -->
```java
 112 |             @Override
 113 |             public void handle(long now) {
 114 |                 double deltaTime = 0;
 115 |                 if (previousFrame != 0) {
 116 |                     deltaTime = (now - previousFrame) / NANOS_PER_SECOND;
 117 |                 }
 118 |                 previousFrame = now;
 119 |                 update(deltaTime);
 120 |             }
```

JavaFX เรียก AnimationTimer.handle(long now) บน JavaFX Application Thread เวลา now มีหน่วยนาโนวินาที เฟรมแรกใช้ dt = 0 เฟรมถัดไปใช้ (now − previousFrame) / 1,000,000,000 เมื่อ pause() เรียก stop() จะรีเซ็ต previousFrame เป็น 0 และเก็บสถานะเดิมไว้ resume() คืนสถานะและเริ่มจับเวลาใหม่ จึงไม่นับเวลาที่พัก

Runnable ใน MainMenu, GameScreen, GameController และ SpriteAnimation ทำหน้าที่ callback สำหรับ UI, restart, menu และ release cue ซอร์ส production ไม่มีการสร้าง Thread เอง ไม่มี Task, Platform.runLater() หรือ synchronized ที่ใช้ควบคุมลูป เทสต์ GameControllerTest ใช้ FutureTask และ Platform.runLater() เพื่อส่ง assertions ไป FX thread ส่วน ProcessBuilder ใน Launcher เปิด JVM ลูกซึ่งเป็นกระบวนการของระบบปฏิบัติการ

ลูปเดียวทำให้การเปลี่ยน model และ Scene Graph เกิดตามลำดับที่อ่านได้ Main.startNewGame() ปิดตัวควบคุมเดิม สลับ root สร้างรอบใหม่และเริ่ม timer ใหม่ ส่วนกลับเมนูหยุดรอบและเปลี่ยนเพลง

<!-- page -->
# 9. กราฟิก ภาพเคลื่อนไหว และเสียง

<!-- pair -->
![ภาพ 9.1 battlefield.png ต้นฉบับที่ GameScreen ใช้](../src/main/resources/assets/maps/battlefield/battlefield.png)

![ภาพ 9.2 archer_attack_sheet_3x2.png ต้นฉบับของ Archer](../src/main/resources/assets/Hero/Bow/archer_attack_sheet_3x2.png)

GameScreen จัดชั้นสนาม แท่น วงรัศมี ศัตรู ฮีโร่ เอฟเฟกต์ และแถบ HP แล้วปรับสเกลแผนที่เท่ากันทั้งสองแกน SpriteAnimation.Frame เก็บจุดตัดและ anchor เพื่อให้เท้าหรือจุดปล่อยยึดที่เดิมเมื่อขนาดเฟรมเปลี่ยน ภาพฮีโร่อื่นใช้ cannon_attack_sheet_3x2.png และ Mage_action.png ศัตรูใช้ robot_movement.png, tank_movement.png, boss_movement.png และชุด *_death.png ที่ตรงกับชนิด

เวลาต่อเฟรมโจมตี 0.08 วินาที เดิน 0.125 และตาย 0.11 จุดปล่อยภาพอยู่ที่เฟรม Archer 3, Gunner 4, Mage 4 โดยใช้ anchor และทิศของ sprite


## 9.1 กระสุนภาพและการจัดการทรัพยากร

*ซอร์ส [src/main/java/ui/SpriteAnimation.java บรรทัด 153–175](../src/main/java/ui/SpriteAnimation.java#L153) · บรรทัดเน้น 155,163,165,166*

<!-- highlight: 155,163,165,166 -->
```java
 153 |     boolean advance(double deltaTime) {
 154 |         if (!playing || deltaTime <= 0 || !Double.isFinite(deltaTime)) {
 155 |             return false;
 156 |         }
 157 |         elapsed += deltaTime;
 158 |         if (looping) {
 159 |             elapsed %= frames.length * frameSeconds;
 160 |         }
 161 |         int frame = firstFrame + (int) (elapsed / frameSeconds);
 162 |         // Fire once even when a long frame skips over the release pose.
 163 |         if (releaseCue != null && frame >= cueFrame) {
 164 |             Runnable cue = releaseCue;
 165 |             releaseCue = null;
 166 |             cue.run();
 167 |         }
 168 |         if (!looping && frame >= frames.length) {
 169 |             playing = false;
 170 |             showFrame(idleFrame);
 171 |             return true;
 172 |         }
 173 |         showFrame(frame % frames.length);
 174 |         return false;
 175 |     }
```

Projectile ใช้ p = elapsed / duration แทรกค่าระหว่างจุดเริ่มและปลาย แกน y ของระเบิดลบ 4 × arcHeight × p × (1 − p) โดย arcHeight = min(32, 0.25 × ระยะ) เวลาบินลูกศร 0.15 วินาที ระเบิด 0.35 และเวท 0.40 ProjectileEffects ใช้ progress เลือกเฟรม ใช้มุมสัมผัสหมุนภาพ และวาด impact จาก arrow_projectile.png, cannon_projectile.png หรือ magic_projectile.png

AssetLoader ค้นใน /assets/ และ cache Image ตาม path ส่วน ImageView สร้างแยกตามตำแหน่ง ถ้าไฟล์ภาพจำเป็นขาดหรือเสียจะรายงานข้อผิดพลาด ภาพ optional ที่ไม่มีไฟล์คืน null

MediaPlayer วน menu_bgm.mp3 หรือ game_bgm.mp3 และ dispose ตัวเก่าเมื่อเปลี่ยนเพลง ส่วน AudioClip เล่น WAV ตาม Effect เสียง combat ใช้ gain 0.6 และเว้นระยะซ้ำ 65 ms ค่าตั้งต้นเพลง 0.35 เอฟเฟกต์ 0.55 ลดเอฟเฟกต์ถึง 0 จะหยุดคลิปเดิม

<!-- page -->
# 10. การทดสอบและคุณภาพโค้ด
## 10.1 ขอบเขตการทดสอบ JUnit

*ตาราง 10.1 ความรับผิดชอบของเทสต์ 6 คลาส*

| คลาส | จำนวน | ขอบเขต |
| --- | --- | --- |
| GameControllerTest | 19 | สถานะเริ่ม การซื้อ รางวัล อัปเกรด HP ผลแพ้ชนะ pause/restart และความเสียหายเทียบกับกระสุนภาพ |
| EnemyTest | 13 | constructor, HP, Damageable, waypoint, เวลาไม่ถูกต้อง และการถึงฐาน |
| GameMapTest | 6 | 18 แท่น, 6 waypoint, index, occupancy และการคืนสำเนารายการ |
| ProjectileTest | 9 | วิถี straight/arc, เวลาบิน ขอบเขต progress ระยะศูนย์ และเป้าหมายตาย |
| WaveManagerTest | 9 | คิวห้ารอบ ลำดับศัตรู เวลา spawn การจบและยกเลิกเวฟ |
| TowerTest | 15 | สถิติ ขอบระยะ คูลดาวน์ ลำดับเป้าหมาย splash และเพดานระดับ |

*ตาราง 10.2 ผลที่สังเกตได้จริง แยกตามสภาพแวดล้อม*

| สภาพแวดล้อม | พบ | ผ่าน | ล้มเหลว | ข้าม |
| --- | --- | --- | --- | --- |
| รายงาน Gradle เดิมใน build/reports/tests/test/index.html | 71 | 52 | 0 | 19 |
| JUnit Platform บนโค้ดปัจจุบัน ค่าเริ่มต้น | 71 | 52 | 0 | 19 |
| JUnit Platform บนโค้ดปัจจุบัน เปิด opt-in และใช้ตัวจำลองจอ | 71 | 71 | 0 | 0 |

GameControllerTest ถูกควบคุมด้วย TOWER_TEST_JAVAFX=true ค่าเริ่มต้นจึงข้าม 19 เทสต์ รอบเสริมใช้ JavaFX 25.0.4 กับ software rendering และแทนชั้นตรวจจอของ JavaFX ด้วย virtual-screen patch ชั่วคราว ไม่เปลี่ยนซอร์สเกมหรือ assertions และไม่ยืนยันการเปิดหน้าต่างหรือเสียงบนเดสก์ท็อปจริง การรัน Gradle ใหม่หยุดก่อนเริ่มงานเพราะ FileLockContentionHandler เปิด socket ไม่ได้ จึงรัน JUnit Platform โดยตรง

<!-- page -->
## 10.2 กรณีทดสอบแบบ Arrange–Act–Assert

*ซอร์ส [src/test/java/tower/TowerTest.java บรรทัด 175–190](../src/test/java/tower/TowerTest.java#L175) · บรรทัดเน้น 184,186,187,188,189*

<!-- highlight: 184,186,187,188,189 -->
```java
 175 |         void gunnerSplashIsCenteredOnTargetAndHitsItOnlyOnce() {
 176 |             Hero gunner = new Gunner(spawn.getX(), spawn.getY());
 177 |             Enemy target = new NormalRobot(map);
 178 |             target.move(1);
 179 |             Enemy nearby = new NormalRobot(map);
 180 |             nearby.move(1.5);
 181 |             Enemy tooFarFromTarget = new NormalRobot(map);
 182 |             List<Enemy> enemies = List.of(target, nearby, tooFarFromTarget);
 184 |             gunner.attack(gunner.findTarget(enemies), enemies);
 186 |             assertFalse(gunner.isInRange(nearby));
 187 |             assertTrue(gunner.isInRange(tooFarFromTarget));
 188 |             assertEquals(35, target.getHp());
 189 |             assertEquals(35, nearby.getHp());
 190 |             assertEquals(60, tooFarFromTarget.getHp());
```
*ซอร์ส [src/test/java/logic/WaveManagerTest.java บรรทัด 51–58](../src/test/java/logic/WaveManagerTest.java#L51) · บรรทัดเน้น 54,55,56,57*

<!-- highlight: 54,55,56,57 -->
```java
  51 |         void firstEnemySpawnsImmediatelyAndNextWaitsForSpawnDelay() {
  52 |             waves.startNextWave();
  54 |             assertNotNull(waves.update(0));
  55 |             assertNull(waves.update(0.75));
  56 |             assertNotNull(waves.update(0.05));
  57 |             assertEquals(6, waves.getRemainingToSpawn());
  58 |         }
```

*ตาราง 10.3 ตัวอย่างจาก assertions ที่มีผลรันจริง*

| เทสต์ | Arrange / Act | Expected และผลที่ผ่าน |
| --- | --- | --- |
| TowerTest 175–191 | วาง Gunner และหุ่นสามตัว แล้วเรียก attack() | HP เป้าหมาย 35 ตัวรองใกล้ 35 ตัวไกลจากจุดกระทบ 60 ยืนยันว่าเป้าหมายหลักโดนครั้งเดียวและรัศมีวัดจากเป้าหมาย |
| WaveManagerTest 51–58 | เริ่มเวฟ แล้วเรียก update(0), update(0.75), update(0.05) | ตัวแรกออกทันที ครั้งที่สองคืน null และครั้งสุดท้ายปล่อยตัวถัดไป เหลือ 6 |
| EnemyTest 82–90 · GameMapTest 66–71 | โจมตี 59 แล้ว 1 / ตรวจ index −1 และ 18 | HP 0 และ dead เป็น true / ทั้งสอง index จองไม่ได้และ getTowerPosition(18) โยน exception |
| ProjectileTest 62–77 | ยิงจาก (0,80) ไป (200,80) อัปเดต 0.175 สองครั้ง | จุดกลาง (100,48) มุม 0 และจบที่ (200,80) ยืนยันยอดโค้งและปลายวิถี |
| GameControllerTest 81–91, 335–340 | ซื้อ Archer ที่แท่นแรก / ทดสอบโจมตีแล้วรอภาพกระสุน | ทองเหลือ 200 และพิกัดตรงกึ่งกลาง / HP ลดลงจากความเสียหายเพียงครั้งเดียว กรณีส่วนนี้ผ่านในรอบ virtual-screen |

ค่าข้างต้นมาจาก assertions ที่ผ่าน ไม่ได้บันทึกตัวเลขกลางเฟรมแยกจากเทสต์ การผ่านในรอบมาตรฐานไม่รวมกรณี GameControllerTest

<!-- page -->
## 10.3 รูปแบบโค้ดและการบำรุงรักษา

*ตาราง 10.4 ตัวอย่างตามซอร์สและ JavaDoc*

| ประเด็น | ตัวอย่างและผลต่อการพัฒนา |
| --- | --- |
| การตั้งชื่อคลาสและเมธอด | WaveManager, GameController และ SpriteAnimation ใช้ PascalCase ส่วน completeWaveIfCleared(), canUpgradeTower() และ updateCooldown() ใช้ lowerCamelCase พร้อมกริยาที่สื่อการทำงาน |
| ตัวแปรและค่าคงที่ | previousFrame, spawnTimer และ currentWaypoint สื่อสถานะที่เก็บ ส่วน STARTING_GOLD, MAX_LEVEL และ SPAWN_DELAY เก็บค่ากติกาเป็นชื่ออ่านได้ |
| ขอบเขตการเข้าถึง | GameController จำกัด changeGold(), stop() และ endGame() เป็น private การซื้อและ pause เป็น public และ GameMap คืนสำเนาข้อมูลเพื่อรักษา occupancy |
| แพ็กเกจและการย่อยเมธอด | controller แยกลำดับ update() ออกจากการย้ายศัตรู โจมตี ลบ และตัดสินผล ui แยกการวาดกระสุนออกไปใน ProjectileEffects |
| ใช้โค้ดร่วม | Enemy.move() และ Hero.findTarget() ใช้ร่วมทุก subtype ส่วน MainMenu.createSettingsControls() ใช้ทั้งเมนูหลักและหน้าพัก |
| จัดการทรัพยากร | AssetLoader cache Image, SoundManager stop/dispose player เก่า และ Main.stop() ปิดรอบกับเสียง |
| เอกสารอ้างอิง | docs/javadoc/index.html และ docs/JavaDoc.pdf อธิบายบทบาท type, field, constructor, method, parameters และการไหลของข้อมูล |

หลักฐานตรวจสอบย้อนกลับอยู่ใน JavaDoc รายคลาส เช่น GameController.update(), Hero.attack(), SoundManager.stopMusic() และ SpriteAnimation.advance() ตัวอย่างที่ยกจากซอร์สในรายงานใช้เลขบรรทัดของ working tree ที่ตรวจ

<!-- page -->
# 11. ติดตั้ง สร้าง และเรียกใช้ Runnable JAR
## 11.1 การติดตั้งและคำสั่ง

ต้องมี JDK 25, graphical desktop, พื้นที่ชั่วคราวที่เขียนได้ และอุปกรณ์เสียงถ้าต้องการฟัง JAR ที่ตรวจมี native สำหรับ macOS Apple silicon ใช้ JDK ARM64 ระบบและสถาปัตยกรรมอื่นยังไม่ได้ยืนยัน

```sh
git clone https://github.com/Ratchaphol01/Tower-Defense.git
cd Tower-Defense
java -version
./gradlew clean test build
./gradlew run
java -jar build/libs/towerD-1.0-SNAPSHOT.jar
./run-game.sh
./gradlew test
TOWER_TEST_JAVAFX=true ./gradlew test
./gradlew javadoc
```

Clone ด้วยบัญชีที่เข้าถึง GitHub ได้ URL ตรงกับ origin ในเครื่อง แต่ไม่ได้ทดสอบ clone ใหม่ Gradle Wrapper อาจต้องดาวน์โหลด Gradle/dependencies ในการรันครั้งแรก ./gradlew run เรียก Main โดยตรง ส่วน java -jar เข้า Launcher และ run-game.sh ใช้ JAVA_HOME หากระบุไว้

ผลเทสต์อยู่ build/reports/tests/test/index.html ส่วน JavaDoc อยู่ build/docs/javadoc/ เปิดชุดส่งงานได้ที่ docs/javadoc/index.html

## 11.2 ผลตรวจ JAR และ ProcessBuilder

*ตาราง 11.1 การตรวจไฟล์ build/libs/towerD-1.0-SNAPSHOT.jar*

| รายการ | ผลที่ตรวจได้ |
| --- | --- |
| ขนาดและความสมบูรณ์ | 71,091,426 ไบต์ ตรวจ CRC ของทุก entry ผ่าน |
| Manifest | Manifest-Version: 1.0 และ Main-Class: application.Launcher |
| ซอร์สและคลาส | 22 ไฟล์ซอร์สใน sources/ และ 30 ไฟล์ .class รวมชนิดซ้อนและ anonymous class |
| ทรัพยากร | เปรียบเทียบไฟล์เกมใน assets/ 91 ไฟล์กับ working tree ตรงกันทุกไบต์ มี META-INF/AUDIO_CREDITS.md |
| JavaFX | JAR ย่อย javafx-base, javafx-graphics, javafx-controls และ javafx-media อยู่ใน META-INF/javafx/ พบ native Mach-O ARM64 13 ไฟล์ |

*ซอร์ส [src/main/java/application/Launcher.java บรรทัด 44–56](../src/main/java/application/Launcher.java#L44) · บรรทัดเน้น 47,48,49,54,55*

<!-- highlight: 47,48,49,54,55 -->
```java
  44 |         Path gameJar = Path.of(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
  45 |         List<String> command = new ArrayList<>();
  46 |         Collections.addAll(command, java.toString(),
  47 |                 "--module-path", moduleDirectory.toString(),
  48 |                 "--add-modules", "javafx.controls,javafx.graphics,javafx.media",
  49 |                 "--enable-native-access=javafx.graphics,javafx.media",
  50 |                 "-cp", gameJar.toString(), "application.Main");
  51 |         Collections.addAll(command, args);
  53 |         // JavaFX needs real JAR files on the module path to load its native libraries.
  54 |         Process game = new ProcessBuilder(command).inheritIO().start();
  55 |         System.exit(game.waitFor());
  56 |     }
```

Launcher แตกโมดูลลงพื้นที่ชั่วคราวและลงทะเบียน deleteOnExit() จากนั้นใช้ Java ใน java.home ตั้ง module path และเปิด Main ด้วย ProcessBuilder.inheritIO() ส่ง args ต่อและคืน exit code จาก waitFor() ผลครั้งนี้มาจากการตรวจ archive และ native binary

<!-- page -->
# 12. ปัญหาและแนวทางแก้ไข

*ตาราง 12.1 ปัญหาเชิงเทคนิคที่ยืนยันได้จากแนวทางในซอร์ส*

| ปัญหาและสาเหตุ | วิธีที่ใช้และผลที่ตรวจได้ |
| --- | --- |
| จุดเท้าสั่นเมื่อ crop ของเฟรมมีขนาดไม่เท่ากัน | Frame เก็บ feetX/feetY และ showFrame() คำนวณ offset จาก anchor สมมติฐานการจัดตำแหน่งจึงอยู่ที่จุดเดียวต่อ sprite |
| เฟรมยาวอาจข้ามจุดปล่อยอาวุธ | advance() ใช้ frame >= cueFrame และล้าง releaseCue ก่อนเรียก callback จึงตรวจช่วงที่ข้ามเฟรมและป้องกันการปล่อยซ้ำ |
| ภาพกระสุนบินหลังเริ่มโจมตีและเป้าหมายอาจตายก่อนภาพถึง | controller ทำ damage ตอน attack() แล้วเก็บพิกัดคงที่ Projectile กับ impact จัดภาพเท่านั้น เทสต์ครอบคลุม HP ไม่ถูกหักครั้งที่สอง |
| JavaFX ต้องโหลด native libraries ผ่าน JAR บน module path | Launcher คัดโมดูลจาก resource ไปยังไฟล์ชั่วคราวแล้วเริ่ม JVM ลูก ตรวจพบทั้งโมดูลและ native library ใน JAR จริง |
| MP3 ใน JAR อาจไม่มี file URL สำหรับ native player | SoundManager.musicSource() พยายามคัดไปเป็นไฟล์ชั่วคราวและมี fallback ถ้า I/O ล้มเหลว พร้อม stop และ dispose MediaPlayer เมื่อเปลี่ยนเพลง |
| พักเกมอาจทำให้ deltaTime เฟรมแรกหลังกลับมาใหญ่ผิดปกติ | stop() และ start() เคลียร์ previousFrame และ handle() ใช้ dt = 0 ในเฟรมแรก จึงไม่กระโดดตามเวลาที่พัก |

ข้อจำกัดในการตรวจครั้งนี้แยกจากวิธีแก้ในซอร์ส สภาพแวดล้อมปฏิเสธ socket ของ Gradle และไม่มีหน้าจอจริงสำหรับ JavaFX จึงใช้ JUnit โดยตรงและจอเสมือนสำหรับผลเสริมกับภาพ

## 12.1 ข้อเสนอสำหรับการพัฒนาต่อ

แยก interface ระหว่าง simulation กับ view เพื่อทดสอบ controller โดยไม่ต้องเริ่ม Toolkit เพิ่มผล build และ smoke test บนเครื่องเป้าหมายพร้อมจอและเสียง และบันทึกที่มาและใบอนุญาตของภาพให้ตรวจย้อนกลับได้ ข้อเสนอเหล่านี้อยู่นอกฟีเจอร์ที่ส่งมอบในโครงงานปัจจุบัน

<!-- page -->
# 13. สรุปผลโครงงาน

เกมส่งมอบการเล่นป้องกันฐานแบบหนึ่งสนาม มีฮีโร่สามชนิด ศัตรูสามชนิด เวฟห้ารอบ ระบบทองและอัปเกรด ผลแพ้ชนะ หน้าพัก และการควบคุมเสียง การจัดเกมให้ข้อมูลและพฤติกรรมส่วนร่วมอยู่ใน Hero กับ Enemy ลดการเขียนซ้ำ ส่วน Gunner แสดงการ override พฤติกรรมโดยคง API ที่ controller เรียกเหมือนเดิม Damageable ทำให้สัญญาการรับความเสียหายและการตายชัดเจน ขณะที่ตัวเก็บข้อมูล private และเมธอดตรวจเงื่อนไขป้องกันการเปลี่ยนสถานะโดยตรง

การทำเกมนี้เชื่อมความรู้ OOP เข้ากับปัญหาเรื่องเวลาและการสะท้อนสถานะบนหน้าจอ การยึดตำแหน่ง sprite และแยก damage จากภาพ projectile ช่วยให้ทดสอบกติกาได้โดยไม่อาศัยเฟรมภาพที่ผู้เล่นเห็น ผล JUnit ปกติผ่าน 52 กรณี และรอบเสริมบนจอเสมือนผ่าน 71 กรณี การตรวจใช้งานบนหน้าจอจริงและเสียงจริงยังอยู่นอกหลักฐานรอบนี้

## 13.1 ภาคผนวกและหลักฐานประกอบ

*ตาราง 13.1 ตำแหน่งไฟล์สำหรับตรวจย้อนกลับ*

| เอกสารหรือหลักฐาน | ตำแหน่ง |
| --- | --- |
| UML ทั้งห้าแบบ | บท 5 ระบุรายการที่รอ export จาก PlantUML Parser และโฟลเดอร์ปลายทางภายใต้ docs/uml/ |
| JavaDoc | docs/JavaDoc.pdf และ docs/javadoc/index.html ใช้อ่าน API ต่อจากตัวอย่างสั้นในรายงาน |
| ผลทดสอบ | docs/report_support/evidence/junit-standard.txt, junit-virtual.txt, gradle-test.txt และรายงาน Gradle เดิมภายใต้ build/reports/tests/test/ |
| คำสั่งติดตั้งและผลตรวจ JAR | บท 11 และ docs/report_support/evidence/jar-inspection.txt |
| ภาพคู่มือ | บท 3 และ docs/report_support/screenshots/ ภาพ pause-settings.jpg แสดงการปรับเสียงจากหน้าพัก |
| ซอร์สที่อ้าง | ใต้แต่ละกล่องโค้ดมี path และช่วงบรรทัดใน production หรือ test |

![ภาพ 13.1 หน้าปรับเสียงจากเมนูพัก](report_support/screenshots/pause-settings.jpg)

**①** ปรับเพลง **②** ปรับเอฟเฟกต์ **③ BACK** หรือ Esc กลับหน้าพัก ก่อนกด RESUME เพื่อเล่นต่อ

<!-- page -->
# 14. เอกสารอ้างอิงและเครดิต
## 14.1 เอกสารเทคนิคและโปรเจกต์

1. Oracle. [Java SE 25 and JDK 25 API Specification](https://docs.oracle.com/en/java/javase/25/docs/api/)
2. OpenJFX. [JavaFX 25 API](https://openjfx.io/javadoc/25/) และ [AnimationTimer](https://openjfx.io/javadoc/25/javafx.graphics/javafx/animation/AnimationTimer.html)
3. JUnit. [JUnit 5.10.0 User Guide](https://docs.junit.org/5.10.0/user-guide/)
4. Gradle. [Gradle 9.2.0 User Manual](https://docs.gradle.org/9.2.0/userguide/userguide.html)
5. [Tower-Defense repository](https://github.com/Ratchaphol01/Tower-Defense) URL ตาม origin ของ local Git
6. โครงงาน. [JavaDoc HTML](javadoc/index.html), [JavaDoc PDF](JavaDoc.pdf), [Gradle configuration](../build.gradle.kts), ซอร์สและเทสต์ใน src/ และ [AUDIO_CREDITS.md](../AUDIO_CREDITS.md)
7. README ของโครงงานฉบับเก็บก่อนทำความสะอาด อ่านจากสำเนาเดิมเพื่อเทียบข้อกำหนดรันและคำสั่ง

## 14.2 ภาพและแบบอักษร

ที่มาของภาพในรายงานระบุได้ถึงไฟล์จริงใน src/main/resources/assets ได้แก่สนาม ชุด sprite UI และ projectile ตามบท 9 ภาพหน้าจอจับจาก Scene ของเกม ไม่พบรายการผู้สร้าง URL ต้นทาง หรือใบอนุญาตของภาพที่ยืนยันได้จากเอกสารโครงงาน จึงเว้นเครดิตภาพภายนอกไว้สำหรับกรอกเมื่อมีหลักฐาน

ตัวเกมใช้ Press Start 2P จาก PressStart2P-Regular.ttf พร้อม [SIL Open Font License 1.1](../src/main/resources/assets/fonts/OFL.txt) รายงานใช้ Thonburi จากระบบ macOS สำหรับภาษาไทยและ Menlo สำหรับโค้ด โดย PDF ฝังชุด glyph ที่ใช้

## 14.3 เพลง

*ตาราง 14.1 เพลงตาม AUDIO_CREDITS.md สัญญาอนุญาต CC0 1.0*

| ไฟล์ในเกม | ชื่อ / ผู้สร้าง | แหล่ง |
| --- | --- | --- |
| menu_bgm.mp3 | Once Upon a Time (loop) · TAD | [OpenGameArt](https://opengameart.org/content/once-upon-a-time-loop) |
| game_bgm.mp3 | Battle RPG Theme · Cleyton Kauffman | [OpenGameArt](https://opengameart.org/content/boss-battle-theme) · [SoundCloud](https://soundcloud.com/cleytonkauffman) |

<!-- page -->
## 14.4 เสียงประกอบ

*ตาราง 14.2 เสียงจาก AUDIO_CREDITS.md ทั้งหมดระบุเป็น CC0 1.0*

| ไฟล์ในเกม | ผู้สร้าง | แหล่งเครดิต |
| --- | --- | --- |
| button_click.wav / hero_upgrade.wav | Joth | [7 Assorted Sound Effects](https://opengameart.org/content/7-assorted-sound-effects-menu-level-up) |
| archer_attack.wav | Ben Jaszczak และ Brian Nelson (Still North Media) | [Medieval Sound Effects – Weapon Textures](https://opengameart.org/content/medieval-sound-effects-weapon-textures) |
| gunner_attack.wav / enemy_death.wav / base_damage.wav | Cosmo Myzrail Gorynych | [CoMiGo’s Bleeps and Bloops](https://comigo.itch.io/bleeps-n-bloops) |
| mage_attack.wav / arrow_hit.wav / hero_deploy.wav | artisticdude | [RPG Sound Pack](https://opengameart.org/content/rpg-sound-pack) |
| explosion.wav | Kenney | [Sci-fi Sounds](https://kenney.nl/assets/sci-fi-sounds) |
| magic_hit.wav | lentikula | [Basic Spell Impacts](https://lentikula.itch.io/freecc0-basic-spell-impacts-sfx) |
| wave_start.wav | Joth | [7 Assorted Sound Effects](https://opengameart.org/content/7-assorted-sound-effects-menu-level-up) |
| victory.wav | Fupi | [Win Jingle](https://opengameart.org/content/win-jingle) |
| defeat.wav | RandomMind | [Medieval: Defeat Theme](https://opengameart.org/content/medieval-defeat-theme) |

AUDIO_CREDITS.md ระบุว่าไฟล์ต้นฉบับที่มีชื่อท้าย _s01, _s04 และ _s06 มาจากชุดรวม [150 Combat Sound Effects](https://opengameart.org/content/150-combat-sound-effects) โดย untamedpixels เพลงพื้นหลังคงรูป MP3 ต้นฉบับ ส่วนเอฟเฟกต์ถูกแปลงเป็น PCM WAV 16-bit และปรับความยาวหรือระดับเสียงตามความจำเป็น สัญญาอนุญาตที่ระบุในโครงงานคือ [CC0 1.0 Universal](https://creativecommons.org/publicdomain/zero/1.0/)

## 14.5 สถานะข้อมูลก่อนส่ง

กรอกมหาวิทยาลัย คณะ ภาควิชา ชื่อและรหัสรายวิชา ชื่อและรหัสนักศึกษาทั้งสอง อาจารย์ ภาคและปีการศึกษาในหน้าปก และเติมข้อมูลที่มาและสิทธิ์ของภาพเมื่อได้รับหลักฐาน

