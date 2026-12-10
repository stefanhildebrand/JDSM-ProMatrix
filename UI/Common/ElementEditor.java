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
public class ElementEditor extends EditorPanel
{
    private ElementPanelInterface elementPanel;
    private MatrixElement element;
    
    String Name, Responsible, Description;
    boolean iDriver;
    String[] Annotations;    
    
    private JLabel elementLabel;
    private JLabel name, responsible, description, idriver;
    private JTextField nameField, responsibleField;
    private JTextArea descriptionArea;
    private JScrollPane descriptionScroller;
    private JCheckBox iDriverCheck;
    private JLabel annotations;
    private JTextField[] annotationsFields;
        
    private JIconButton newAnnotation;
    private JIconButton Fertig;
        
    private int annCount;

    private boolean dsm;
    
    public ElementEditor (MatrixElement element, ElementPanelInterface elementPanel, boolean dsm)
    {
        super ();
        
        this.element = element;
        this.elementPanel = elementPanel;
        this.dsm = dsm;
        
        Name = element.getName();
        if (element.getResponsible() != null)
        {
            Responsible = element.getResponsible().getInitials();
        }
        else
        {
            Responsible = Conf.getConf().getEntry("NoResponsibleError");
        }
        Description = element.getDescription();
        iDriver = element.getInterfaceDriver();
        Annotations = element.getAnnotations();
        annCount = element.getAnnotationsCount();
        
        initWindow ();
    }
    
    public void reset (MatrixElement element, String Name, String Responsible, String Description, boolean iDriver, String[] Annotations, ElementPanelInterface elementPanel)
    {
        //super ();//("Beziehung bearbeiten");
        this.removeAll();
        
        this.element = element;
        this.elementPanel = elementPanel;
        
        this.Name = Name;
        this.Responsible = Responsible;
        this.Description = Description;
        this.iDriver = iDriver;
        this.Annotations = Annotations;
        
        if (Annotations != null)
        {
            annCount = Annotations.length;
        }
        
        initWindow ();
        revalidate();
        repaint();
    }
    
    private void initWindow ()
    {
        this.setLayout (new GridLayout(0, 2));
        
        name = new JLabel ("Name: ");
        //name.setBorder(BorderFactory.createEtchedBorder());
        responsible = new JLabel ("Verantwortlicher: ");
        //responsible.setBorder(BorderFactory.createEtchedBorder());
        
        description = new JLabel ("Beschreibung: ");
        //description.setBorder(BorderFactory.createEtchedBorder());
        
        idriver = new JLabel (Conf.getConf().getEntry("iDriver")+":");
        
        annotations = new JLabel ("Anmerkungen: ");
        //annotations.setBorder(BorderFactory.createEtchedBorder());
        
        
        nameField = new JTextField (Name);
        responsibleField = new JTextField (Responsible);
        
        descriptionArea = new JTextArea (Description);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        descriptionScroller = new JScrollPane (descriptionArea);
        
        iDriverCheck = new JCheckBox (Conf.getConf().getEntry("iDriver"));
        iDriverCheck.setSelected(element.getInterfaceDriver() || this.iDriver);
        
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
        //this.getRootPane().setDefaultButton(Fertig);
        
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
        
        addComponents();
    }


    private void addComponents ()
    {
        add (name);
        name.setPreferredSize(new Dimension (160, 85));
        add (nameField);
        add (responsible);
        add (responsibleField);
        add (idriver);
        add (iDriverCheck);
        add (description);
        add (descriptionScroller);
        
        if (annCount > 0)
        {
            //System.err.println ("annCount = " + annCount);
            add (annotations);
            for (int i = 0; i < annCount-1; ++i)
            {
                add (annotationsFields[i]);
                add (new JLabel());
            }
            add (annotationsFields[annCount-1]);
        }
        add (new JLabel());
        add (newAnnotation);
        add (new JLabel());
        //add (Fertig);
        
        //setPreferredSize (new Dimension (450, 450+ (50*Math.max(0, element.getAnnotationsCount()))));
        //setBounds (200, 200, 450, 450+ (50*Math.max(0, element.getAnnotationsCount())));
        this.setBorder (BorderFactory.createEmptyBorder(5, 5, 5, 5));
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
        /**TODO!!!**/
        
        
        reset (element, nameField.getText(), responsibleField.getText(), descriptionArea.getText(), iDriverCheck.isSelected(), annotationsStr, elementPanel);
        this.setBounds(bounds);
        //setVisible (false);
    }
    
    public void finish ()
    {
        element.setName(nameField.getText());
        //TODO
        //Responsible fehlt!!!
        element.setDescription (descriptionArea.getText());
        
        element.setInterfaceDriver(iDriverCheck.isSelected());
        
        String[] annotations = new String[annCount];
        for (int i = 0; i < annCount; ++i)
        {
            annotations[i] = annotationsFields[i].getText();
        }
        element.setAnnotations(annotations);
        //entryPanel.endEdit();
        if (elementPanel != null)
        {
            elementPanel.update();
        }
        setVisible(false);
    }
}
