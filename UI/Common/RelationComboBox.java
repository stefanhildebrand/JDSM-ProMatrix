package UI.Common;
import Datastructure.*;
import Util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Beschreiben Sie hier die Klasse RelationComboBox.
 * 
 * @author Stefan Hildebrand
 * @version seit 0.4.6.1
 */
public class RelationComboBox extends JComboBox
{
    String[][] values;
    
    private MatrixElement patron;
    private MatrixElement client;
    private boolean dsm;
    
    public RelationComboBox (String[][] values, int selectedItem, MatrixElement patron, MatrixElement client, boolean dsm)
    {
        this.values = values;
        this.patron = patron;
        this.client = client;
        this.dsm = dsm;
        
        this.addItem (Conf.getConf().getIntEntry("defRel"));
        for (int i = 0; i < values.length; ++i)
        {
            this.addItem (i);
        }
                
        relValRenderer relValueRenderer = new relValRenderer (values);
        relValueRenderer.setPreferredSize (new Dimension (80, 40));
        this.setRenderer (relValueRenderer);
        this.setMaximumRowCount (10);
        
        relValEditor relValueEditor = new relValEditor (values);
        relValueEditor.setPreferredSize (new Dimension (80,40));
        this.setEditor(relValueEditor);
        
        this.setEditable(true);
        
        if (selectedItem >= -1)
        {
            this.setSelectedIndex(selectedItem+1);
        }
        
        this.addActionListener (new ComboBoxUpdateListener ());
        
        update();
                
        //resetBorder();
    }
   
    public double getRelationValue ()
    {
        Integer selectedValue = (Integer) getSelectedItem();
        if (selectedValue.equals(Conf.getConf().getIntEntry("defRel")))
        {
            return selectedValue;
        }
        else
        {
            return Double.parseDouble(values[selectedValue.intValue()][0]);
        }
    }
    
    public void resetBorder ()
    {
        this.setBorder(BorderFactory.createLineBorder(Color.decode ("#" + Conf.getConf().getEntry("clusterBorderColor")), 1));
    }
    
    class ComboBoxUpdateListener implements ActionListener 
    {
        //private DSMElement patron, client;
        //RelationComboBox comboBox;

        /*public ComboBoxUpdateListener (DSMElement patron, DSMElement client, RelationComboBox comboBox)
        {
            this.patron = patron;
            this.client = client;
            this.comboBox = comboBox;
        }*/

        public void actionPerformed (ActionEvent e)
        {
            update();
        }
    }

    public void update ()
    {
        if (dsm && (client.getInterfaceDriver() && !patron.getInterfaceDriver() && this.getRelationValue() > 0))
        {
            Color warningColor = Color.decode ("#" + Conf.getConf().getEntry("warningColor"));
            this.setBorder(BorderFactory.createLineBorder(warningColor, Conf.getConf().getIntEntry("BorderThickness")));
        }
        else
        {
            this.resetBorder();
        }
    }
    
    
    class relValEditor extends JLabel implements ComboBoxEditor
    {
        private String[][] values;
        Object item;
        
        public relValEditor (String[][] values)
        {
            this.values = values;
            
            setOpaque (true);
            setHorizontalAlignment (CENTER);
            setVerticalAlignment (CENTER);
        }
        
        public Component getEditorComponent()
        {
            return this;
        }
        
        public void setItem (Object anObject)
        {
            this.item = anObject;
            int selectedIndex = ((Integer)anObject).intValue();
            
            if (new Integer(selectedIndex).equals (Conf.getConf().getIntEntry("defRel")))
            {
                setText (Conf.getConf().getEntry("defText"));
                setBackground (Color.decode ("#" + Conf.getConf().getEntry("errorBackgroundColor")));
                setForeground (Color.decode ("#" + Conf.getConf().getEntry("errorTextColor")));
            }
            else
            {
                Color backgroundColor = Util.colorFromIndex (values, selectedIndex);
                setBackground (backgroundColor);
                setForeground (Util.foregroundColorToBackground(backgroundColor));
            
                setText (values[selectedIndex][0]);
            }
        }
        
        public Object getItem ()
        {
            return item;
        }
        
        public void selectAll ()
        {
            //doNothing
        }
        
        public void addActionListener (ActionListener l)
        {
            //?
        }
        public void removeActionListener (ActionListener l)
        {
            
        }
    }
    
    class relValRenderer extends JLabel implements ListCellRenderer
    {
        String[][] values;
        
        public relValRenderer (String[][] values)
        {
            this.values = values;
            
            setOpaque (true);
            setHorizontalAlignment (CENTER);
            setVerticalAlignment (CENTER);
        }
        
        public Component getListCellRendererComponent (JList list, Object value, int index,
        boolean isSelected, boolean cellHasFocus)
        {
            int selectedIndex = ((Integer)value).intValue();

            if (new Integer(selectedIndex).equals (Conf.getConf().getIntEntry("defRel")))
            {
                setText (Conf.getConf().getEntry("defText"));
                setBackground (Color.decode ("#" + Conf.getConf().getEntry("errorBackgroundColor")));
                setForeground (Color.decode ("#" + Conf.getConf().getEntry("errorTextColor")));
            }
            else
            {
                Color backgroundColor = Util.colorFromIndex (values, selectedIndex);
                setBackground (backgroundColor);
                setForeground (Util.foregroundColorToBackground(backgroundColor));
            
                setText (values[selectedIndex][0]);
            }
            
            if (isSelected)
            {
                this.setBorder(BorderFactory.createLineBorder(Color.decode ("#" + Conf.getConf().getEntry("clusterBorderColor")), Conf.getConf().getIntEntry("clusterBorderThickness")));
            }
            else
            {
                this.setBorder (null);
            }
            //Hier kann noch Krams erledigt werden
            
            return this;
        }
    }
}
