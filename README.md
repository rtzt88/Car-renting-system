# Autókölcsönző

Konzolos autókölcsönző alkalmazás, ami előzetes regisztráció nélkül használható. A foglaláshoz csak a bérlő neve, irányítószáma és lakcíme kell, a fizetés pedig a helyszínen, átvételkor történik.

## Mit tud a program?

- **Jármű fajták:**
  - Sima autó (`StandardCar`): 10 000 Ft / nap
  - Kisállatbarát autó (`PetFriendlyCar`): 12 000 Ft / nap
  - Van (`Van`): 14 500 Ft / nap
- **Dátumkezelés és ütközésvizsgálat:** `LocalDate`-tel számol, így a hónapokon átnyúló bérléseket (pl. jan. 3. – jan. 15.) és a foglalások közti ütközéseket is kezeli. Egy autó maximum 30 napra vihető el.
- **Kedvezmény:** 7 vagy több napos bérlésnél 10% lejön a végösszegből.
- **Bizonylat:** A rögzített foglalások szöveges bizonylatként kilistázhatók (`Exportable` interfész).

## Futtatás

JDK 17 vagy újabb kell hozzá.

1. Nyisd meg a projektet IntelliJ IDEA-ban.
2. Ha a `src` mappa még nem kék, állítsd be forráskönyvtárnak (jobb klikk → *Mark Directory as* → *Sources Root*).
3. Futtasd a `hu.rental.Main` osztályt.

## Használat (példa)

Indítás után a főmenüből a `3`-as opcióval indítható új foglalás:

```text
Mettől (felvétel napja): 2027-01-03
Meddig (visszahozatal napja): 2027-01-15

Szabad autók 2027-01-03 és 2027-01-15 között (12 nap):
Díjszabás: Heti kedvezményes díjszabás (7+ nap: 10% kedvezmény a végösszegből)
  [1] Toyota Corolla (AA-BB-101) - Sima autó | Napi díj: 10000 Ft --> Végösszeg (12 napra): 108000 Ft
  ...

Adja meg a kiválasztott autó ID számát: 1
Név: Kiss János Gábor
Irányítószám (4 számjegy): 7621
Lakcím (város, utca, házszám): Pécs, Király utca 12.
