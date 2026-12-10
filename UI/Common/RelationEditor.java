package UI.Common;
import Datastructure.*;
import Util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


/**
 * Beschreiben Sie hier die Klasse RelationEditor.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class RelationEditor extends JFrame
{
    private EntryPanel entryPanel;
    private MatrixEntry relation;
    
    private MatrixElement patron, client;
    
    String[][] values;
    
    String /*Name, */Responsible, RelValue, Description;
    String[] Annotations;    
    
    private JLabel relationLabel;
    private JLabel name, responsible, relValue, description;
    private JTextField nameField, responsibleField;//, relValueField;
    private RelationComboBox relValueBox;
    private JTextArea descriptionArea;
    private JScrollPane descriptionScroller;
    private JLabel annotations;
    private JTextField[] annotationsFields;
    
    private JIconButton newAnnotation;
    private JIconButton Fertig;
        
    private int annCount;
    
    private int selectedItem = -1;
    
    private boolean dsm;
    
    public RelationEditor (MatrixEntry relation, EntryPanel entryPanel, MatrixElement patron, MatrixElement client, boolean dsm)
    {
        super ("RelationEditor Beziehung zwischen " + patron.getName() + " und " + client.getName());
        
        this.relation = relation;
        this.entryPanel = entryPanel;
        
        this.patron = patron;
        this.client = client;
        
        this.dsm = dsm;
        
        values = Conf.getConf().getValues();
        values = Util.sortByDoubleName(values);
        
        //Name = relation.getName();
        if (relation.getResponsible() != null)
        {
            Responsible = relation.getResponsible().getInitials();
        }    
        RelValue = "" + relation.getValue();
        Description = relation.getDescription();
        Annotations = relation.getAnnotations();
        annCount = relation.getAnnotationsCount();
        
        double selectedValue = relation.getValue();
        selectedItem = Util.indexFromValue(values, selectedValue);
        
        initWindow ();
    }
    
    public RelationEditor (MatrixEntry relation, /*String Name,*/ String Responsible, int selectedItem/*String RelValue*/, String Description, String[] Annotations, EntryPanel entryPanel, MatrixElement patron, MatrixElement client)
    {
        super ("Beziehung bearbeiten");
        
        this.relation = relation;
        this.entryPanel = entryPanel;
        
        this.patron = patron;
        this.client = client;
        
        values = Conf.getConf().getValues();
        values = Util.sortByDoubleName(values);
        
        //this.Name = Name;
        this.Responsible = Responsible;
        //this.RelValue = RelValue;
        this.selectedItem = selectedItem;
        this.Description = Description;
        this.Annotations = Annotations;
        
        if (Annotations != null)
        {
            annCount = Annotations.length;
        }
        
        initWindow ();
    }

    private void initWindow ()
    {
        this.setLayout (new BorderLayout());
        JPanel ContentPanel = new JPanel();
        ContentPanel.setLayout (new GridLayout(0, 2));
        
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                try {
                    Double.parseDouble((String)(relValueBox.getSelectedItem()));//(relValueField.getText());
                    finish();
                }
                catch (Exception ex)
                {
                    setVisible(false);
                }
            }
        });
        
        name = new JLabel ("<html><h4>Beziehung: " + client.getName() + " hängt ab von " + patron.getName() + "<br></br></h4></html>", SwingConstants.CENTER);
        name.setBorder (BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        //name = new JLabel ("Name: ");
        //name.setBorder(BorderFactory.createEtchedBorder());
        responsible = new JLabel ("Verantwortlicher: ");
        //responsible.setBorder(BorderFactory.createEtchedBorder());
        relValue = new JLabel ("Abhängigkeitsgrad: ");
        //relValue.setBorder(BorderFactory.createEtchedBorder());
        
        description = new JLabel ("Beschreibung: ");
        //description.setBorder(BorderFactory.createEtchedBorder());
        annotations = new JLabel ("Anmerkungen: ");
        //annotations.setBorder(BorderFactory.createEtchedBorder());
        
        
        //nameField = new JTextField (Name);
        responsibleField = new JTextField (Responsible);
        
        //zwei Spalten: Spalte eins: Wert
        //Spalte zwei: Farbe als hex-Wert
        relValueBox = new RelationComboBox (values, selectedItem, patron, client, dsm);
     
        descriptionArea = new JTextArea (Description);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        descriptionScroller = new JScrollPane (descriptionArea);
        
        newAnnotation = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("AddElemIcon"), "Neue Anmerkung", false);
        newAnnotation.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry("AddElemIconClicked"));
        newAnnotation.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                addAnnotation();
            }
        });
        
        Fertig = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("FinishedIcon"), "Fertig", false);
        Fertig.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("FinishedIconClicked"));
        //Fertig.setBorder(BorderFactory.createEtchedBorder());
        Fertig.setBorderPainted(true);
        Fertig.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                finish();
            }
        });
        this.getRootPane().setDefaultButton(Fertig);
        
        if (annCount > 0)
        {
            annotationsFields = new JTextField[annCount];
            for (int i = 0; i < annCount; ++i)
            {
                annotationsFields[i] = new JTextField (Annotations[i]);
            }
        }
        else
        {
            annCount = 0;
        }
        
        addComponents(ContentPanel);
    }

    private void addComponents (JComponent father)
    {
        this.add (name, BorderLayout.PAGE_START);
        //add (new JLabel());
        //add (nameField);
        father.add (responsible);
        father.add (responsibleField);
        father.add (relValue);
        father.add (relValueBox);
        //add (relValueField);
        father.add (description);
        father.add (descriptionScroller);
        
        if (annCount > 0)
        {
            //System.err.println ("annCount = " + annCount);
            father.add (annotations);
            for (int i = 0; i < annCount-1; ++i)
            {
                father.add (annotationsFields[i]);
                father.add (new JLabel());
            }
            father.add (annotationsFields[annCount-1]);
        }
        father.add (new JLabel());
        father.add (newAnnotation);
        father.add (new JLabel());
        
        this.add (father, BorderLayout.CENTER);
        
        this.add (Fertig, BorderLayout.PAGE_END);
        
        int windowHeight = 500+ (50*Math.max(0, relation.getAnnotationsCount()));
        int windowWidth = 450;
        
        PointerInfo info = MouseInfo.getPointerInfo();
        Point location = info.getLocation();
   
        int xPos = location.x;
        int yPos = location.y;
        
        setBounds (xPos, yPos, windowWidth, windowHeight);
        this.getRootPane().setBorder (BorderFactory.createEmptyBorder(5, 5, 5, 5));
        setVisible(true);
    }
    
    private void addAnnotation ()
    {        
        String[] annotationsStr;
        if (annotationsFields != null)
        {
            annotationsStr = new String[annotationsFields.length +1];
            for (int i = 0; i < annotationsFields.length; ++i)
            {
                annotationsStr[i] = annotationsFields[i].getText();
            }
        }
        else
        {
            annotationsStr = new String[1];
        }
        annotationsStr[annotationsStr.length - 1] = "Neue Anmerkung";
        
        
        Rectangle bounds= getBounds();
        bounds.height += 50;
        RelationEditor annotationSubstitute = new RelationEditor (relation, /*nameField.getText(),*/ responsibleField.getText(), /*relValueField.getText()*/ (int) relValueBox.getSelectedItem(), descriptionArea.getText(), annotationsStr, entryPanel, patron, client);
        annotationSubstitute.setBounds(bounds);
        setVisible (false);
    }
    
    private void finish ()
    {
        //relation.setName(nameField.getText());
        //TODO
        //Responsible fehlt!!!
        Integer selectedValue = (Integer) relValueBox.getSelectedItem();
        if (selectedValue.equals(Conf.getConf().getIntEntry("defRel")))
        {
            relation.setValue(selectedValue);
        }
        else
        {
            relation.setValue (Double.parseDouble(values[selectedValue.intValue()][0]));
        }
        //relation.setValue(Double.parseDouble (relValueField.getText()));
        relation.setDescription (descriptionArea.getText());
        
        String[] annotations = new String[annCount];
        for (int i = 0; i < annCount; ++i)
        {
            annotations[i] = annotationsFields[i].getText();
        }
        relation.setAnnotations(annotations);
        //entryPanel.endEdit();
        entryPanel.update();
        setVisible(false);
    }
}
