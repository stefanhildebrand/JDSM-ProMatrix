 import UI.Common.*;
 
 import UI.MDM.*;

 import Util.*;
/**
 */
public class Starter
{
    public static void main(String[] args) 
    {
        //new CUI();
        
        StarterGraf Sg = new StarterGraf(); // Hier Multithreading?
        try{Thread.sleep (500);} catch (Exception ex){}
        Sg.setVisible(false);
        
        new MDMGUI (Conf.getConf().getEntry("version"));
    }
}
