Vorgehen zippen:

Projekt öffnen:
- Lesen aller Einträge der aktuellen Version im Archiv
- Alle Dateien einlesen und Inhalte im ProjectManager abspeichern

In Projekt schreiben:
- Kopie des bestehenden Archivs anlegen (nio.Files-Kopie)
- Neuen Versions-Ordner im Original-Archiv anlegen
- Alle aktuellen speichernden Daten aus ProjectManager abfragen und in neue Version speichern
- [Hashsummen-Test]
- Löschen der Archiv-Kopie

Für Versionierung:
- Kennzeichne automatische (schreibbedingte) Versionsänderung ggü. erwünschter
--> Zeige Nutzer nur erwünschte Versionen an

Idealerweise: Überschreiben existierender Dateien wird möglich


Für Löschen existierender Dateien: durchlaufe Aufräumprozess,
- sodass Archiv neu angelegt wird, aber ohne "gelöschte" Dateien

Alte Versionen löschen:
- Kopie des bestehenden Archivs anlegen (nio.Files-Kopie)
- Original-Archiv löschen
- Ersatzarchiv anlegen
- Nur den aktuellsten Versions-Ordner in Ersatzarchiv kopieren
- [Hashsummen-Test]
- Löschen der Archiv-Kopie


Archiv-Ordnerstruktur:
@23.1   --> Gewünschte Version 23, automatische Subversion 1
@23.2
@24.1
@24.2
@24.3
    DSM
        DSM0
        DSM1
            DSM1.dsm
            DSM1clustered_01-20-30.dsm      --> Clustered mit powcc = 0.1, powbid = 2.0, powcc = 3.0
            -- Sequenced wird nicht mitgespeichert, da sehr schnell zu berechnen
    DMM
        DMM0-1
            DMM0-1.dmm
        DMM0-2
            DMM0-2.dmm
        DMM1-2
            DMM1-2.dmm
    Misc
    versionData.pvd         -->  Datum etc. aufnehmen
    
