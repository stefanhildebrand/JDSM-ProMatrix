package SAR;

import Datastructure.*;
import java.util.*;

import Datastructure.DSMAlgo.DSMCluster;
import Util.*;

/**
 * Beschreiben Sie hier die Klasse Opener.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class Opener
{
    private final String separator = Conf.getConf().getEntry("separator");
    private final String subseparator = Conf.getConf().getEntry("subseparator");
    private final String lineseparator = Conf.getConf().getEntry("lineseparator"); 
    
    int count;


    private MatrixElement[] elements;
    private MatrixEntry[][] entries;
    private int[] elementIndices;
    private Person[] persons;
    private DSMCluster[] clusters;

    private String matrixName = "";
    
    
    public Opener ()
    {
    }
    
    public DSM openMatrix  (String[] fileText)
    {
        ArrayList <String> fileContent = new ArrayList <String>();
        
        for (int i = 0; i < fileText.length; ++i)
        {
                if (!fileText[i].replaceAll(" ", "").startsWith ("#") && !fileText[i].replaceAll(" ", "").isEmpty())
                {
                    if (Conf.getConf().isTesting())
                    {
                        System.out.println (fileText[i]);
                    }
                    fileContent.add(fileText[i]);
                }
        }

        String[][] sectionLines = splitSections (fileText);
        if (fileContent.get(2).startsWith("name"))
        {
            matrixName = fileContent.get(2).replaceAll(" ", "").split("=")[1];
        }
        
        count = Integer.parseInt (fileContent.get(1).replaceAll(" ", "").split("=")[1]);
        
        openPersons (sectionLines[3]);
        openElements (sectionLines[1]);
        openEntries (sectionLines[2]);

        if (sectionLines.length > 4) {
            openElementIndices (sectionLines[4][0]);
        } else {
            elementIndices = new int[elements.length];
            for (int i = 0; i < elements.length; i++) {
                elementIndices[i] = i;
            }
        }
        if (sectionLines.length > 5)
        {
            openClusters (sectionLines[5]);
        }

        
        DSM matrix = new DSM(entries, elements, elementIndices);
        matrix.setClusters(clusters);
        matrix.setName(matrixName);
        
        return matrix;
    }
    
    private String[][] splitSections (String[] fileContent)
    {
        ArrayList <String[]> sectionsList = new ArrayList <String[]>();
        
        int contentIndex = 0;
        while (contentIndex < fileContent.length) //Abbruchbedingung ändern
        {
            ArrayList <String> sectionLines = new ArrayList <String> ();
            while (contentIndex < fileContent.length && !fileContent[contentIndex].equals (lineseparator))
            {
                if (!fileContent[contentIndex].replaceAll(" ", "").startsWith ("#") && !fileContent[contentIndex].replaceAll(" ", "").isEmpty())
                {
                    sectionLines.add (fileContent[contentIndex]);
                }
                ++contentIndex;
            }
            sectionsList.add (sectionLines.toArray (new String[0]));
            ++contentIndex;
        }
        
        return sectionsList.toArray (new String[0][0]);
    }

    private int[] openElementIndices (String elementIndicesString) {
        String[] elementIndicesStrings = elementIndicesString.split(separator);
        elementIndices = new int[elementIndicesStrings.length];

        for (int i = 0; i < elementIndicesStrings.length; i++){
            elementIndices[i] = Integer.parseInt(elementIndicesStrings[i]);
        }

        return elementIndices;
    }

    private MatrixElement[] openElements (String[] elementStrings)
    {
        elements = new MatrixElement[elementStrings.length];
        for (int i = 0; i < elementStrings.length; ++i)
        {
            String[] eString = elementStrings[i].split(separator);
            String name = eString[0];
            String description = eString[1];
            boolean iDriver = Boolean.parseBoolean(eString[2]);
            Person responsible = getPersonFromSaveID (eString[3]);
            String[] annotations = null;
            if (eString.length > 4)
            {
                annotations = eString[4].split(subseparator);
            }
            
            elements[i] = new MatrixElement(null, name, description, iDriver, responsible, annotations);
        }
        return elements;
    }

    private MatrixEntry[][] openEntries (String[] entryStrings)
    {
        entries = new MatrixEntry[count][count];
        for (int i = 0; i < count; ++i)
        {
            for (int j = 0; j < count; ++j)
            {
                String[] eString = entryStrings [i*count + j].split(separator);
                String name = eString[0];
                double value = Double.parseDouble (eString[1]);
                String description = eString[2];
                Person responsible = getPersonFromSaveID (eString[3]);
                String[] annotations = null;
                if (eString.length > 4)
                {
                    annotations = eString[4].split(subseparator);
                }
                entries[i][j] = new MatrixEntry(value, name, description, responsible, annotations);
            }
        }
        return entries;
    }
    
    private Person getPersonFromSaveID (String ID)
    {
        for (Person person : persons) {
            if (person.getSaveID().equals(ID)) return person;
        }
        return null;
    }
    
    private Person[] openPersons (String[] personStrings)
    {
        persons = new Person[personStrings.length];
        for (int i = 0; i < personStrings.length; ++i)
        {
            String[] pString = personSplit(personStrings[i], separator);
            persons[i] = new Person (pString[2], pString[3], pString[1]);
            persons[i].setSaveID (pString[0]);
        }
        return persons;
    }
    
    private String[] personSplit (String content, String separator)
    {
        ArrayList <String> output = new ArrayList <String>();
        
        char[] charCont = content.toCharArray();
        char[] sepCont = separator.toCharArray();
        
        ArrayList <Character> buffer = new ArrayList <Character>();
        
        for (int i = 0; i < charCont.length; ++i)
        {
            if (charCont[i] != sepCont[0])
            {
                buffer.add (charCont[i]);
            }
            else
            {
                boolean sepComplete = true;
                if (i+sepCont.length > charCont.length)
                {
                    sepComplete = false;
                }
                for (int f = i; f < charCont.length && f < i+sepCont.length; ++f)
                {
                    if (charCont[f] != sepCont[f-i])
                    {
                        sepComplete = false;
                    }                    
                }
                if (sepComplete)
                {
                    Character[] buffered = buffer.toArray (new Character[0]);
                    StringBuilder outBuf = new StringBuilder();
                    for (Character charry : buffered)
                    {
                        outBuf.append(charry);
                    }
                    output.add (outBuf.toString());
                    buffer = new ArrayList <Character>();
                    i += sepCont.length -1;
                }
                else
                {
                    buffer.add (charCont[i]);
                }
            }
        }

        {
            Character[] buffered = buffer.toArray (new Character[0]);
                StringBuilder outBuf = new StringBuilder();
                for (Character charry : buffered)
                {
                    outBuf.append(charry);
                }
                output.add (outBuf.toString());
        }
        return output.toArray (new String[0]);
    }
    private MatrixElement getElementFromName (String name)
    {
        for (MatrixElement element : elements) {
            if (element.getName().equals(name)) return element;
        }
        return null;
    }
    
    private DSMCluster[] openClusters (String[] clusterStrings)
    {
        clusters = new DSMCluster[clusterStrings.length];
        
        for (int i = 0; i < clusterStrings.length; ++i)
        {
            String[] cString = clusterStrings[i].split(separator);
            String ID = cString[0];
            String[] elementNames = cString[1].split(subseparator);
            MatrixElement[] cElements = new MatrixElement[elementNames.length];
            for (int j = 0; j < elementNames.length;++j)
            {
                cElements[j] = getElementFromName (elementNames[j]);
            }
            clusters[i] = new DSMCluster (cElements, ID);
            for (MatrixElement elem : clusters[i].getElements())
            {
                if (elem != null)
                    elem.setCluster(clusters[i]);
            }
        }
        return clusters;
    }
}
