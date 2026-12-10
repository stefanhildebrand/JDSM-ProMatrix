package SAR;

import Datastructure.*;
import java.util.*;
import Util.*;

/**
 * Beschreiben Sie hier die Klasse DMMOpener.
 * 
 * @author Stefan Hildebrand 
 * @version seit 0.4.7
 */
public class DMMOpener
{
    private final String separator = Conf.getConf().getEntry("separator");
    private final String subseparator = Conf.getConf().getEntry("subseparator");
    private final String lineseparator = Conf.getConf().getEntry("lineseparator"); 
    
    int lineCount;
    int columnCount;

    private MatrixEntry[][] entries;
    private Person[] persons;


    public DMMOpener ()
    {
    }
    
    public DMM openMatrix  (String[] fileText)
    {
        ArrayList <String> fileContent = new ArrayList <String>();
        
        for (int i = 0; i < fileText.length; ++i)
        {
                if (!fileText[i].replaceAll(" ", "").startsWith ("#") && !fileText[i].replaceAll(" ", "").equals(""))
                {
                    if (Conf.getConf().isTesting())
                    {
                        System.out.println (fileText[i]);
                    }
                    fileContent.add(fileText[i]);
                }
        }
        
        
        String[][] sectionLines = splitSections (fileText);

        lineCount = Integer.parseInt (fileContent.get(1).replaceAll(" ", "").split("=")[1]);
        columnCount = Integer.parseInt (fileContent.get(2).replaceAll (" ", "").split("=")[1]);
        
        openPersons (sectionLines[2]);
        entries = openEntries (sectionLines[1]);

        return new DMM (entries, null, null);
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
                if (!fileContent[contentIndex].replaceAll(" ", "").startsWith ("#") && !fileContent[contentIndex].replaceAll(" ", "").equals(""))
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
    
    private MatrixElement[] openElements (String[] elementStrings)
    {
        MatrixElement[] elements = new MatrixElement[elementStrings.length];
        for (int i = 0; i < elementStrings.length; ++i)
        {
            String[] eString = elementStrings[i].split(separator);
            String name = eString[0];
            String description = eString[1];
            boolean iDriver = Boolean.valueOf(eString[2]);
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
        entries = new MatrixEntry[lineCount][columnCount];
        for (int i = 0; i < lineCount; ++i)
        {
            for (int j = 0; j < columnCount; ++j)
            {
                String[] eString = entryStrings [i*columnCount + j].split(separator);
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
        for (int i = 0; i < persons.length; ++i)
        {
            if (persons[i].getSaveID().equals (ID)) return persons[i];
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
                    StringBuffer outBuf = new StringBuffer ();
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
        /*if (charCont[charCont.length -1]==separator)
        {
            output.add ("");
        }
        else*/
        {
            Character[] buffered = buffer.toArray (new Character[0]);
                StringBuffer outBuf = new StringBuffer ();
                for (Character charry : buffered)
                {
                    outBuf.append(charry);
                }
                output.add (outBuf.toString());
                buffer = new ArrayList <Character>();
        }
        return output.toArray (new String[0]);
    }
}
