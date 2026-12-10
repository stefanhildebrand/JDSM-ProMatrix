package UI.DMM;

import Util.*;

import javax.swing.filechooser.*;

import java.io.File;
public class DMMFileFilter extends FileFilter 
{
        private String[] endings;
        private String name;
       
        public DMMFileFilter(String[] endings, String name) {
            this.name = name;
            this.endings = endings;
        }
        
        public DMMFileFilter ()
        {
            name = "Alle DMM-Files";
            endings = Conf.getConf().getEntry ("DMMFileEndings").split(Conf.getConf().getEntry ("FileEndingsSeparator"));
        }
       
        @Override
        public boolean accept(File f) {
            if(f == null) return false;
           
            // Ordner anzeigen
            if(f.isDirectory()) return true;
           
            // true, wenn File gewuenschte Endung besitzt
            for (int i = 0; i < endings.length; ++i)
            {
                if (f.getName().toLowerCase().endsWith (endings[i])) return true;
            }
            return false;
        }
 
        @Override
        public String getDescription() {
            StringBuffer endingsBuf = new StringBuffer();
            endingsBuf.append (name + " (");
            for (int i = 0; i < endings.length-1; ++i) endingsBuf.append (endings[i] + ",  ");
            endingsBuf.append (endings[endings.length-1]);
            return endingsBuf.toString() + " )";
        }
        
        protected String[] getEndings ()
        {
            return endings;
        }
}