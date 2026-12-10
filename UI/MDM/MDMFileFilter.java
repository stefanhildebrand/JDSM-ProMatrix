package UI.MDM;

import Util.*;

import javax.swing.filechooser.*;

import java.io.File;
/**
 * Write a description of class MDMFileFilter here.
 * 
 * @author Stefan Hildebrand
 * @version seit 0.6.2
 */
public class MDMFileFilter extends FileFilter
{
    private String ending;
    private String name;

    public MDMFileFilter(String ending, String name) {
        this.name = name;
        this.ending = ending;
    }

    public MDMFileFilter ()
    {
        name = "Alle MDM-Projektdateien";
        ending = Conf.getConf().getEntry ("MDMFileEnding");
    }

    @Override
    public boolean accept(File f) {
        if(f == null) return false;

        // Ordner anzeigen
        if(f.isDirectory()) return true;

        // true, wenn File gewuenschte Endung besitzt
        if (f.getName().toLowerCase().endsWith (ending)) return true;
        
        return false;
    }

    @Override
    public String getDescription() {
        return (name + " (" + ending + ")");
    }
    
    public String getEnding ()
    {
        return ending;
    }
}
