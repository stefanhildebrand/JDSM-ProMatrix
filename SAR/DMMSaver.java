package SAR;

import Datastructure.*;

import java.util.*;
import Util.*;

/**
 * Beschreiben Sie hier die Klasse DMMSaver.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class DMMSaver
{
    private final String version = "version = " +  Conf.getConf().getEntry("version");
    
    private final String separator = Conf.getConf().getEntry("separator");
    private final String subseparator = Conf.getConf().getEntry("subseparator");
    private final String lineseparator = Conf.getConf().getEntry("lineseparator");
    
    int lineCount;
    int columnCount;

    private DMM dmm;
    private MatrixElement[] elementsInLines;
    private MatrixElement[] elementsInColumns;
    private Person[] persons;

    public DMMSaver ()
    {
    }
    
    public String[] getSaveString (DMM dmm)
    {
        this.dmm = dmm;

        lineCount = dmm.getLineCount();
        columnCount = dmm.getColumnCount();
        
        elementsInLines = dmm.getElementsInLines();
        elementsInColumns = dmm.getElementsInCols();

        initialisePersons();
        
        ArrayList<String> saveList = new ArrayList<String> ();
        saveList.add (Conf.getConf().getEntry("DMM-File-FirstLine") + "Speicherfile");
        saveList.add (version);
        saveList.add ("lineCount = " + lineCount);
        saveList.add ("columnCount = " + columnCount);
        saveList.add (lineseparator);
        saveList.add ("# Beziehungen");
        saveList.addAll(entrySaveStrings());
        saveList.add (lineseparator);
        saveList.add ("# Personen");
        saveList.addAll (personSaveStrings());
        saveList.add (lineseparator);
        
        return saveList.toArray (new String[0]);
    }

    private ArrayList <String> entrySaveStrings ()
    {
        ArrayList <String> saveStrings = new ArrayList <String>();
        
        for (int i = 0; i < lineCount; ++i)
        {
            for (int j = 0; j < columnCount; ++j)
            {
                StringBuilder entryBuffer = new StringBuilder();
                entryBuffer.append (dmm.getEntryRaw(i, j).getName());
                if (dmm.getEntryRaw(i, j).getName().isEmpty())
                {
                    entryBuffer.append (Conf.getConf().getEntry("NoNameError"));
                }
                entryBuffer.append (separator);
                entryBuffer.append (dmm.getEntryRaw(i, j).getValue());
                entryBuffer.append (separator);
                entryBuffer.append (dmm.getEntryRaw(i, j).getDescription());
                entryBuffer.append (separator);
                entryBuffer.append (dmm.getEntryRaw(i, j).getResponsible().getSaveID());
                entryBuffer.append (separator);
                for (int h = 0; h < dmm.getEntryRaw(i, j).getAnnotationsCount(); ++h)
                {
                    entryBuffer.append (dmm.getEntryRaw(i, j).getAnnotationAt(h));
                    entryBuffer.append (subseparator);
                }
                entryBuffer.append (separator);
                saveStrings.add (entryBuffer.toString());
            }
        }
        return saveStrings;
    }
    
    private ArrayList <String> personSaveStrings ()
    {
        ArrayList <String> saveStrings = new ArrayList <String>();
        
        for (int i = 0; i < persons.length; ++i)
        {
            StringBuffer personBuffer = new StringBuffer();
            personBuffer.append (persons[i].getSaveID());
            personBuffer.append (separator);
            personBuffer.append (persons[i].getTitle());
            personBuffer.append (separator);
            personBuffer.append (persons[i].getFirstName());
            personBuffer.append (separator);
            personBuffer.append (persons[i].getLastName());
            saveStrings.add(personBuffer.toString());
        }
        return saveStrings;//.toArray(new String[0]);
    }
    
    private void initialisePersons ()
    {
        persons = new Person[0];
        for (int i = 0; i < elementsInColumns.length; ++i)
        {
            if (elementsInColumns[i].getResponsible() == null)
            {
                elementsInColumns[i].setResponsible(new Person ("", ""));
            }
            if (!containsPerson (elementsInColumns[i].getResponsible()))
            {
                insertPerson (elementsInColumns[i].getResponsible());
            }
        }
        for (int i = 0; i < elementsInLines.length; ++i)
        {
            if (elementsInLines[i].getResponsible() == null)
            {
                elementsInLines[i].setResponsible(new Person ("", ""));
            }
            if (!containsPerson (elementsInLines[i].getResponsible()))
            {
                insertPerson (elementsInLines[i].getResponsible());
            }
        }
        for (int i = 0; i < dmm.getLineCount(); ++i)
        {
            for (int j = 0; j < dmm.getColumnCount(); ++j)
            {
                if (dmm.getEntryRaw(i, j).getResponsible() == null)
                {
                    dmm.getEntryRaw(i, j).setResponsible(new Person ("", ""));
                }
                if (!containsPerson (dmm.getEntryRaw(i, j).getResponsible()))
                {
                    insertPerson (dmm.getEntryRaw(i, j).getResponsible());
                }
            }
        }
    }
    
    /*
     * insertPerson und containsPerson unverändert vom DSMSaver übernommen!
     */
    private Person[] insertPerson (Person person)
    {
        Person[] tempPersons = new Person[persons.length + 1];
        for (int i = 0; i < persons.length; ++i)
        {
            tempPersons[i] = persons[i];
        }
        tempPersons[persons.length] = person;
        tempPersons[persons.length].setSaveID("pID"+persons.length);
        persons = tempPersons;
        return tempPersons;
    }
    private boolean containsPerson (Person person)
    {
        for (int i = 0; i < persons.length; ++i)
        {
            if (persons[i] == person)
            {
                return true;
            }
        }
        return false;
    }
}
