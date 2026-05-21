<div align="center">

# 🏨 Hotel Management App

### Aplicație desktop modernă pentru gestionarea unui hotel

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-Desktop-blue?style=for-the-badge)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-336791?style=for-the-badge&logo=postgresql)
![IntelliJ IDEA](https://img.shields.io/badge/IDE-IntelliJ%20IDEA-purple?style=for-the-badge&logo=intellijidea)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow?style=for-the-badge)

</div>

---

## 📌 Despre proiect

**Hotel Management App** este o aplicație desktop realizată în **JavaFX**, conectată la o bază de date **PostgreSQL**, creată pentru gestionarea activităților principale dintr-un hotel.

Aplicația permite administrarea **clienților**, **camerelor**, **rezervărilor**, **serviciilor** și **rapoartelor**, într-un mod organizat și ușor de utilizat.

Proiectul este dezvoltat în **IntelliJ IDEA** și folosește principiile **programării orientate pe obiecte**, având codul împărțit pe module clare pentru a fi mai ușor de înțeles, modificat și extins.

---

## 🎯 Scopul aplicației

Scopul proiectului este realizarea unei aplicații practice pentru administrarea unui hotel, unde utilizatorul poate lucra cu date salvate într-o bază de date reală.

Prin acest proiect au fost aplicate cunoștințe despre:

| Domeniu | Tehnologii / concepte |
|---|---|
| Limbaj de programare | Java 17 |
| Interfață grafică | JavaFX, FXML |
| Design | CSS |
| Bază de date | PostgreSQL |
| Conectare la DB | JDBC |
| Organizare cod | POO, MVC, DAO, Service |
| Mediu de dezvoltare | IntelliJ IDEA |

---

## ✨ Funcționalități principale

| Modul | Descriere |
|---|---|
| 👤 **Clienți** | Gestionarea informațiilor despre clienții hotelului |
| 🛏️ **Camere** | Administrarea camerelor și verificarea disponibilității |
| 📅 **Rezervări** | Crearea și gestionarea rezervărilor |
| 🧾 **Servicii** | Evidența serviciilor suplimentare oferite clienților |
| 📊 **Rapoarte** | Pregătirea zonei pentru statistici și rapoarte |

---

## 🎨 Design și interfață

Interfața aplicației a fost îmbunătățită cu ajutorul fișierelor **CSS**, pentru a avea un aspect mai modern și mai apropiat de o aplicație reală.

Au fost stilizate mai multe elemente vizuale:

- meniul lateral;
- butoanele;
- fundalul aplicației;
- formularele;
- tabelele;
- paginile principale;
- culorile;
- spațierea elementelor.

Designul a fost gândit pentru a fi simplu, clar și ușor de folosit.

---

## 🧠 Logica aplicației

Aplicația este construită pe o structură clară, unde fiecare parte are rolul ei:

```text
FXML → Controller → Service → DAO → Database
```

Fișierele **FXML** sunt folosite pentru interfața grafică, controllerele gestionează acțiunile utilizatorului, clasele **Service** conțin logica aplicației, iar clasele **DAO** se ocupă de comunicarea cu baza de date **PostgreSQL**.

Această organizare face codul mai curat, mai ușor de înțeles și mai simplu de dezvoltat în continuare.

---

## 🛠️ Tehnologii utilizate

| Tehnologie | Rol în proiect |
|---|---|
| **Java 17** | Limbajul principal de programare |
| **JavaFX** | Crearea aplicației desktop |
| **FXML** | Structura interfeței grafice |
| **CSS** | Stilizarea interfeței |
| **Maven** | Gestionarea dependențelor |
| **JDBC** | Conectarea aplicației la baza de date |
| **PostgreSQL** | Stocarea și gestionarea datelor |
| **IntelliJ IDEA** | Mediul de dezvoltare folosit |

---

## 📁 Structura proiectului

```text
src/main/java/com/hotel/
│
├── controller/      # Controller-ele pentru paginile aplicației
├── model/           # Clasele principale ale aplicației
├── dao/             # Clase pentru accesul la baza de date
├── service/         # Logica aplicației
├── db/              # Conexiunea cu baza de date
├── util/            # Clase ajutătoare
└── Main.java        # Clasa principală
```

```text
src/main/resources/com/hotel/
│
├── view/            # Fișiere FXML
└── style/           # Fișiere CSS
```

---

## 🗄️ Baza de date

Baza de date este realizată în **PostgreSQL** și conține tabele pentru principalele componente ale aplicației.

| Tabel | Rol |
|---|---|
| `clienti` | Stochează datele clienților |
| `camere` | Stochează informații despre camere |
| `angajati` | Păstrează datele angajaților |
| `servicii` | Conține serviciile disponibile |
| `rezervari` | Gestionează rezervările |
| `rezervari_servicii` | Leagă rezervările de serviciile alese |

Tabelele sunt conectate prin **chei primare** și **chei străine**, pentru a păstra datele organizate și corecte.

Prin conectarea aplicației la baza de date, informațiile pot fi salvate, citite, modificate și gestionate mai eficient.

---

## ▶️ Rularea aplicației

Pentru rularea proiectului este necesară instalarea **Java 17**, configurarea bazei de date **PostgreSQL** și deschiderea proiectului în **IntelliJ IDEA**.

### 1. Clonează proiectul

```bash
git clone https://github.com/username/hotel-management-app.git
cd hotel-management-app
```

### 2. Deschide proiectul în IntelliJ IDEA

Proiectul se deschide în **IntelliJ IDEA** ca proiect Maven. După deschidere, IntelliJ IDEA va încărca automat dependențele din fișierul `pom.xml`.

### 3. Verifică versiunea Java

```bash
java -version
```

### 4. Configurează conexiunea la PostgreSQL

În clasa responsabilă de conectare, modifică datele după baza ta de date:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/hotel_db";
private static final String USER = "postgres";
private static final String PASSWORD = "parola_ta";
```

### 5. Rulează aplicația

Sau poate fi pornită cu Maven:

```bash
mvn javafx:run
```


## ✅ Ce a fost îmbunătățit

În timpul dezvoltării proiectului au fost îmbunătățite mai multe aspecte importante:

| Îmbunătățire | Descriere |
|---|---|
| ✅ Organizare cod | Codul a fost structurat mai clar pe pachete |
| ✅ Interfață | UI-ul a fost îmbunătățit prin JavaFX și FXML |
| ✅ Design | Au fost adăugate stiluri CSS pentru un aspect modern |
| ✅ Logică | Butoanele și meniurile au început să execute acțiuni reale |
| ✅ Bază de date | Aplicația este conectată la PostgreSQL |
| ✅ Extensibilitate | Proiectul poate fi dezvoltat mai ușor în continuare |

---

## 🔮 Planuri viitoare

Pe viitor, aplicația poate fi extinsă prin:

- implementarea completă a operațiilor CRUD;
- adăugarea unui sistem de autentificare pentru administrator;
- validarea datelor introduse;
- generarea de rapoarte;
- exportarea informațiilor în PDF sau Excel;
- crearea unui dashboard cu statistici;
- îmbunătățirea designului aplicației.

---

## 👨‍💻 Autor

| Informație | Detalii |
|---|---|
| **Realizat de** | Numele tău |
| **Instituția** | CEITI |
| **Proiect** | Practică JavaFX + Bază de Date |
| **Tip aplicație** | Desktop App |
| **Mediu de dezvoltare** | IntelliJ IDEA |
| **Bază de date** | PostgreSQL |
| **Status** | În dezvoltare |

---

## 📌 Status proiect

| Componentă | Status |
|---|---|
| Interfață principală | ✅ Creată |
| Design CSS | ✅ Îmbunătățit |
| Structură proiect | ✅ Organizată |
| Conexiune PostgreSQL | ✅ Configurată |
| Logică de bază | ✅ Începută |
| CRUD complet | 🔜 În dezvoltare |
| Rapoarte | 🔜 Planificat |

---

<div align="center">

## ⭐ Hotel Management App

**Un proiect practic pentru învățarea JavaFX, PostgreSQL și dezvoltării aplicațiilor desktop.**

</div>
