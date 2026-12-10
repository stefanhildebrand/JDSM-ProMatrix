package SAR;

import Datastructure.*;

import java.util.*;

import Datastructure.DSMAlgo.DSMCluster;
import Util.*;

/**
 * Beschreiben Sie hier die Klasse Saver.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class DSMSaver
{
    private final String version = "version = " +  Conf.getConf().getEntry("version");
    
    private final String separator = Conf.getConf().getEntry("separator");
    private final String subseparator = Conf.getConf().getEntry("subseparator");
    private final String lineseparator = Conf.getConf().getEntry("lineseparator");
    
    int count;

    private MatrixElement[] elements;
    private Person[] persons;
    private DSMCluster[] clusters;
    private int[] elementIndices;
    
    public DSMSaver()
    {
    }
    
    public String[] getSaveString (DSM dsm)
    {
        count = dsm.getDimension();
        
        elements = dsm.getElements();
        clusters = dsm.getClusters();
        initialisePersons(dsm);
        elementIndices = dsm.getElementIndices();
        
        ArrayList<String> saveList = new ArrayList<String> ();
        saveList.add (Conf.getConf().getEntry("DSM-File-FirstLine") + "Speicherfile");
        saveList.add (version);
        saveList.add ("count = " + count);
        saveList.add ("name = " + dsm.getName());
        saveList.add (lineseparator);

        saveList.add ("# Elemente");
        saveList.addAll(elementSaveStrings());
        saveList.add (lineseparator);
        saveList.add ("# Beziehungen");
        saveList.addAll(entrySaveStrings(dsm));
        saveList.add (lineseparator);
        saveList.add ("# Personen");
        saveList.addAll (personSaveStrings());
        saveList.add (lineseparator);
        saveList.add(elementIndicesSaveString());
        if (dsm.getClusters() != null)
        {
            saveList.add (lineseparator);
            saveList.add ("# Clusters");
            saveList.addAll (clusterSaveStrings());
        }
        saveList.add (lineseparator);
        
        return saveList.toArray (new String[0]);
    }
    private String elementIndicesSaveString()
    {
        StringBuilder lineBuffer = new StringBuilder();

        for (int i = 0; i < elements.length; ++i)
        {
            lineBuffer.append(elementIndices[i]);
            lineBuffer.append(separator);
        }
        return lineBuffer.toString();
    }
    
    private ArrayList <String> elementSaveStrings()
    {
        ArrayList <String> saveStrings = new ArrayList <String>();
        
        for (int i = 0; i < elements.length; ++i)
        {
            StringBuilder lineBuffer = new StringBuilder();
            lineBuffer.append (elements[i].getName());
            lineBuffer.append (separator);
            lineBuffer.append (elements[i].getDescription());
            lineBuffer.append (separator);
            lineBuffer.append (elements[i].getInterfaceDriver());
            lineBuffer.append (separator);
            if (elements[i].getResponsible() != null)
            {
                lineBuffer.append (elements[i].getResponsible().getSaveID());
            }
            lineBuffer.append (separator);
            for (int j = 0; j < elements[i].getAnnotationsCount(); ++j)
            {
                lineBuffer.append (elements[i].getAnnotationAt(j));
                lineBuffer.append (subseparator);
            }
            lineBuffer.append (separator);
            saveStrings.add(lineBuffer.toString());
        }
        return saveStrings;
    }
    
    private ArrayList <String> entrySaveStrings (DSM dsm)
    {
        ArrayList <String> saveStrings = new ArrayList <String>();
        
        for (int i = 0; i < dsm.getDimension(); ++i)
        {
            for (int j = 0; j < dsm.getDimension(); ++j)
            {
                StringBuilder entryBuffer = new StringBuilder();
                entryBuffer.append (dsm.getEntryRaw(i, j).getName());
                if (dsm.getEntryRaw(i, j).getName().isEmpty())
                {
                    entryBuffer.append (Conf.getConf().getEntry("NoNameError"));
                }
                entryBuffer.append (separator);
                entryBuffer.append (dsm.getEntryRaw(i, j).getValue());
                entryBuffer.append (separator);
                entryBuffer.append (dsm.getEntryRaw(i, j).getDescription());
                entryBuffer.append (separator);
                entryBuffer.append (dsm.getEntryRaw(i, j).getResponsible().getSaveID());
                entryBuffer.append (separator);
                for (int h = 0; h < dsm.getEntryRaw(i, j).getAnnotationsCount(); ++h)
                {
                    entryBuffer.append (dsm.getEntryRaw(i, j).getAnnotationAt(h));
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
        return saveStrings;
    }
    
    private ArrayList<String> clusterSaveStrings ()
    {
        ArrayList <String> saveStrings = new ArrayList <String>();
        
        for (int i = 0; i < clusters.length; ++i)
        {
            StringBuilder clusterBuffer = new StringBuilder();
            clusterBuffer.append (clusters[i].getID());
            clusterBuffer.append (separator);

            for (int j = 0; j < clusters[i].getElementLength(); ++j)
            {
                clusterBuffer.append (clusters[i].getElementAt(j).getName());
                clusterBuffer.append (subseparator);
            }
            saveStrings.add (clusterBuffer.toString());
        }
        return saveStrings;//.toArray(new String[0]);
    }
    
    private void initialisePersons (DSM dsm)
    {
        persons = new Person[0];
        for (int i = 0; i < dsm.getDimension(); ++i)
        {
            if (dsm.getElement(i).getResponsible() == null)
            {
                dsm.getElement(i).setResponsible(new Person ("", ""));
            }
            if (!containsPerson (dsm.getElement(i).getResponsible()))
            {
                insertPerson (dsm.getElement(i).getResponsible());
            }
        }
        for (int i = 0; i < dsm.getDimension(); ++i)
        {
            for (int j = 0; j < dsm.getDimension(); ++j)
            {
                if (dsm.getEntry(i, j).getResponsible() == null)
                {
                    dsm.getEntry(i, j).setResponsible(new Person ("", ""));
                }
                if (!containsPerson (dsm.getEntry(i, j).getResponsible()))
                {
                    insertPerson (dsm.getEntry(i, j).getResponsible());
                }
            }
        }
    }
    
    private Person[] insertPerson (Person person)
    {
        Person[] tempPersons = new Person[persons.length + 1];
        System.arraycopy(persons, 0, tempPersons, 0, persons.length);
        tempPersons[persons.length] = person;

        tempPersons[persons.length].setSaveID("pID"+persons.length);
        persons = tempPersons;
        return tempPersons;
    }
    private boolean containsPerson (Person person)
    {
        for (Person value : persons) {
            if (value == person) {
                return true;
            }
        }
        return false;
    }
}
