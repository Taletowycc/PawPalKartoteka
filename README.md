# PawPal Kartoteka

Java Swing aplikacija povezana s lokalnom MongoDB bazom podataka za vođenje evidencije pasa u skloništu **PawPal**.

## Struktura projekta
- `src/Main.java` – pokretanje aplikacije, konekcije i početnih podataka
- `src/MongoDBConnection.java` – povezivanje na lokalni MongoDB server (`mongodb://localhost:27017`, baza `PawPalDB`)
- `src/PasDAO.java` – CRUD operacije nad kolekcijom `Psi`, udomljavanje i dnevnik aktivnosti
- `src/KartotekaGUI.java` – grafički interfejs (Swing) s tablicom, formom, padajućim popisima i izvozom izvještaja
- `lib/` – MongoDB Java Sync Driver 4.11.3 biblioteke (`sync`, `core`, `bson`)

## Funkcionalnosti
- Prikaz svih pasa iz baze u tablici (`JTable`) i automatski unos 4 početna psa (*Rex, Luna, Boris, Zara*) pri prvom pokretanju.
- Upis novog psa (**Upiši psa**) uz izbor statusa (`U skloništu`, `Udomljen`, `Na liječenju`) i veličine (`Mali`, `Srednji`, `Veliki`).
- Ažuriranje odabranog kartona u MongoDB bazi po njegovom `_id` polju (**Ažuriraj**).
- Brisanje pogrešno unesenog psa uz dijalog potvrde (**Briši**).
- Udomljavanje psa (**Udomi psa**) koje mijenja status u `Udomljen`, dok zapis ostaje u bazi radi historije.
- Export statističkog izvještaja u `izvjestaj_pawpal.txt` (**Export**).
- **Bonus**: automatsko bilježenje svih akcija s vremenskom oznakom u `dnevnik_aktivnosti.log`.

## Setup i pokretanje
1. Provjeriti da je Windows servis **MongoDB** pokrenut (`services.msc`).
2. Otvoriti projekat u IntelliJ IDEA (JDK 11) i provjeriti da su tri JAR biblioteke iz foldera `lib/` dodane pod `Project Structure -> Modules -> Dependencies`.
3. Pokrenuti `src/Main.java`.