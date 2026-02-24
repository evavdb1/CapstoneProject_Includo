- adjust all documentation

- adjust tree

- db schema in documentatie

- Bij de ontw doelen de naam van leerling invoegen vooraan de zin...?

- paswoord production (temp passw for user, userService!)

- SecurityConfig:
    * corsConfigurationSource (adjust frontend origins)
    * enable frame options (L179)

- gebruiker-logo plaatsen waar nodig / includo-logo waar het moet blijven.
 
- raporten en verslagen in grijstinten printen standaard en spaarstand, geen keuze

- childId (LL-2026-0001) aanpassen aan nummering eigen aan centrum of scholengroep? of enkel voor app?



-------------------------------------------------------------------------------
Opmerkingen mee te geven aan gebruikers:
  * officiële doelen beginnen met 'de leerling', de bijkomende doelen beginnen met ww (in enkelvoud)/naam llg
  * bij ontw doelen, T7 bevat de domeinen DO (dovencultuur) en VG (vlaamse gebarentaal). die blijven ook na 2030 behouden!
  * geen optie om username te wijzigen (ivm. logs)
  * GroeiVerslag is tussentijds rapport
    GroeiRapport is eind-van-het-jaar-rapport
  * Evaluaties gekoppeld aan het gekoppelde doel van de leerling, niet aan de leerling en niet aan een doel
  * Verschil Leerlingen en Zoeken:

--------------------------------------------------------------------------------
## FLOW admin
- doelen aanwezig? importeren
- school aanmaken
- user aanmaken

## FLOW LEERONDERSTEUNER niet-schoolgebonden / alle kinderen
- aanmaken doelen
- aanmaken kind en dossier?
- evalueren
- rapport genereren

## FLOW LEERKRACHT, ZORGLEERKRACHT schoolgebonden / enkel kinderen school
- aanmaken kind en dossier
- iac uploaden
- aanmaken doelen
- evalueren
- rapport genereren
  
## FLOW CLB niet-schoolgebonden / alle kinderen
- aanmaken doelen
- evalueren
- rapport genereren
 
## FLOW DIRECTEUR schoolgebonden / enkel kinderen school
- aanmaken kind en dossier
- iac uploaden
- aanmaken doelen
- evalueren
- rapport genereren
