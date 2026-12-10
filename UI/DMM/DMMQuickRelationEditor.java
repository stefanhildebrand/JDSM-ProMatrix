package UI.DMM;

import UI.Common.*;

import Datastructure.*;
import Util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Beschreiben Sie hier die Klasse QuickRelationEditor.
 * 
 * @author Stefan Hildebrand
 * @version seit 0.4.6.1
 */
public class DMMQuickRelationEditor extends JFrame
{
    private DMM dmm;
    private DMMGUI gui;
    private int elemIndex;
    MatrixElement elem;
    MatrixElement[] relElems;

    private final int lineHeight = 50;

    private JLabel elementName;
    private JTabbedPane togglePane;

    private JPanel relElemHeadings;
    private JLabel relElemPartnerElem;
    private JLabel relElemValue;
    private JLabel relElemRelation;
    private JLabel relElemDescription;


    private JPanel relElemPanel;

    private JPanel relElemContainer;
    private JPanel[] relElemLines;
    private JLabel[] relElemElements;
    private RelationComboBox[] relElemValueSelectors;
    private JTextField[] relElemRelationNames;

    private JTextArea[] relElemDescriptions;


    private ElementEditor elementPanel;
    
    private JPanel buttonBand;
    private JIconButton okButton;
    private JIconButton cancelButton;
    
    private boolean elemInLine;

    public DMMQuickRelationEditor (DMMGUI gui, DMM dmm, int elemIndex, MatrixElement elem, MatrixElement[] relElems, boolean elemInLine)
    {
        this.gui = gui;
        this.dmm = dmm;
        this.elemIndex = elemIndex;
        this.elem = elem;
        this.relElems = relElems;
        this.elemInLine = elemInLine;

        initRelElemHeadings();
        initRelElemPanel();
        initButtonBand();
        initWindow();
    }

    private void initRelElemHeadings()
    { 
        relElemPartnerElem = new JLabel ("<html><h5>PartnerElement</h5></html>", SwingConstants.CENTER);
        relElemValue = new JLabel ("<html><h5>Wert</h5></html>", SwingConstants.CENTER);
        relElemRelation = new JLabel ("<html><h5>Beziehung</h5></html>", SwingConstants.CENTER);
        relElemDescription = new JLabel ("<html><h5>Beschreibung</h5></html>", SwingConstants.CENTER);

        relElemHeadings = new JPanel();
        relElemHeadings.setLayout (null);

        int lineHeight = 30;

        relElemHeadings.add (relElemPartnerElem);
        relElemPartnerElem.setBounds (5, 0/*+i*lineHeight*/, 150, lineHeight);
        relElemPartnerElem.setPreferredSize(new Dimension(150, lineHeight));

        relElemHeadings.add (relElemValue);
        relElemValue.setBounds (170, 0/*+i*lineHeight*/, 100, lineHeight);
        relElemValue.setPreferredSize (new Dimension (100, lineHeight));

        relElemHeadings.add (relElemRelation);
        relElemRelation.setBounds (285, 0/*+i*lineHeight*/, 120, lineHeight);
        relElemRelation.setPreferredSize(new Dimension (120, lineHeight));

        relElemHeadings.add (relElemDescription);
        relElemDescription.setBounds (420, 0/*+i*lineHeight*/, 160, lineHeight);
        relElemDescription.setPreferredSize(new Dimension (160, lineHeight));

        relElemHeadings.setPreferredSize (new Dimension (600, lineHeight));
    }

    private void initButtonBand ()
    {
        okButton = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("FinishedIcon"), "Fertig", false);
        okButton.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("FinishedIconClicked"));
        okButton.setBorderPainted(true);
        okButton.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    finish();
                }
            });
        this.getRootPane().setDefaultButton(okButton);

        cancelButton = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("CancelIcon"), "Abbrechen", false);
        cancelButton.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("CancelIconClicked"));
        cancelButton.setBorderPainted(true);
        cancelButton.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    cancel();
                }
            });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout (new BorderLayout());
        buttonPanel.add (okButton, BorderLayout.LINE_START);
        buttonPanel.add (cancelButton, BorderLayout.LINE_END);

        buttonBand = new JPanel();
        buttonBand.setLayout (new BorderLayout());
        buttonBand.add (buttonPanel, BorderLayout.LINE_END);

        //TODO!!!
    }

    private void initWindow()
    {
        elementPanel = new ElementEditor (elem, null, false);
        
        elementName = new JLabel ("<html><h1>Element: " + elem.getName() + "</h1></html>");

        togglePane = new JTabbedPane (JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        togglePane.addTab ("Element " + elem.getName(), new JScrollPane(elementPanel));
        togglePane.addTab ("verbunden mit", relElemPanel);

        this.setLayout (new BorderLayout());
        this.add (elementName, BorderLayout.PAGE_START);
        this.add (togglePane, BorderLayout.CENTER);
        this.add (buttonBand, BorderLayout.PAGE_END);

        pack();
        setBounds (20, 20, 640, 800);
        setLocationRelativeTo(getParent());
        setTitle ("QuickRelationEditor  " + elem.getName());
        
        setVisible(true);
    }

    private void initRelElemPanel ()
    {
        relElemPanel = new JPanel();
        relElemContainer = new JPanel();
        int dimension = relElems.length;

        relElemLines = new JPanel[dimension];

        relElemElements = new JLabel[dimension];
        relElemValueSelectors = new RelationComboBox[dimension];
        relElemRelationNames = new JTextField[dimension];
        relElemDescriptions = new JTextArea[dimension];

        relElemContainer.setLayout (null);

        for (int i = 0; i < dimension; ++i)
        {
            /*if (i == elemIndex)
            {
                //do Something to signal the matching
            }
            else*/
            {
                relElemElements[i] = new JLabel ("<html>"+relElems[i].getName()+/*"<br>"+Core.getElement(i).getResponsible().getInitials()+*/"</html>");
                if (relElems[i].getInterfaceDriver())
                {
                    Color iDriverColor = Color.decode ("#" + Conf.getConf().getEntry("iDriverTextColor"));
                    relElemElements[i].setBorder(BorderFactory.createLineBorder(iDriverColor, Conf.getConf().getIntEntry("BorderThickness")));
                }
                MatrixEntry entry;
                if (elemInLine)
                {
                    entry = dmm.getEntry(elemIndex, i);
                }
                else
                {
                    entry = dmm.getEntry(i, elemIndex);
                }
                if (elemInLine)
                {
                    relElemValueSelectors[i] = new RelationComboBox (Util.sortByDoubleName(Conf.getConf().getValues()), Util.indexFromValue(Conf.getConf().getValues(), entry.getValue()), elem, elem, false); 
                }
                else
                {
                    relElemValueSelectors[i] = new RelationComboBox (Util.sortByDoubleName(Conf.getConf().getValues()), Util.indexFromValue(Conf.getConf().getValues(), entry.getValue()), elem, elem, false); 
                }
                
                relElemValueSelectors[i].update ();
                
                relElemRelationNames[i] = new JTextField (entry.getName());
                relElemDescriptions[i] = new JTextArea (entry.getDescription());
                relElemDescriptions[i].setLineWrap(true);
                relElemDescriptions[i].setWrapStyleWord(true);

                relElemLines[i] = new JPanel();
                relElemLines[i].setLayout(null);

                relElemLines[i].add (relElemElements[i]);
                relElemElements[i].setBounds (5, 0/*+i*lineHeight*/, 150, lineHeight);
                relElemElements[i].setPreferredSize(new Dimension(150, lineHeight));
                relElemLines[i].add (relElemValueSelectors[i]);

                relElemValueSelectors[i].setBounds (170, 0/*+i*lineHeight*/, 100, lineHeight);
                relElemValueSelectors[i].setPreferredSize (new Dimension (100, lineHeight));
                relElemLines[i].add (relElemRelationNames[i]);

                relElemRelationNames[i].setBounds (285, 0/*+i*lineHeight*/, 120, lineHeight);
                relElemRelationNames[i].setPreferredSize(new Dimension (120, lineHeight));

                JScrollPane descriptScroller = new JScrollPane (relElemDescriptions[i]);
                relElemLines[i].add (descriptScroller);
                descriptScroller.setBounds (420, 0/*+i*lineHeight*/, 160, lineHeight);
                descriptScroller.setPreferredSize(new Dimension (160, lineHeight));

                relElemContainer.add (relElemLines[i]);
                relElemLines[i].setBounds (5, (5+i*(lineHeight+10)), 6000, lineHeight+5);
            }
        }
        //TODO!!!

        relElemContainer.setSize (550, (dimension+1)*(lineHeight+10));
        relElemContainer.setPreferredSize(new Dimension (610, (dimension+1)*(lineHeight+10)));

        JScrollPane relElemScroller = new JScrollPane (relElemContainer, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        relElemPanel.setLayout (new BorderLayout());
        relElemPanel.add(relElemHeadings, BorderLayout.PAGE_START);
        relElemPanel.add (relElemScroller, BorderLayout.CENTER);
    }

    private void finish ()
    {
        elementPanel.finish();
        
        int dimension = relElems.length;
        for (int i = 0; i < dimension; ++i)
        {
            /*if (i == elemIndex)
            {
                //TODO
            }
            else*/
            {
                //=======Clients========

                //RelationComboBox[] relElemValueSelectors;
                MatrixEntry relElemRel;
                if (elemInLine)
                {
                    relElemRel = dmm.getEntry(elemIndex, i);
                }
                else
                {
                    relElemRel = dmm.getEntry(i, elemIndex);
                }
                
                relElemRel.setValue(relElemValueSelectors[i].getRelationValue());

                relElemRel.setName(relElemRelationNames[i].getText());

                relElemRel.setDescription(relElemDescriptions[i].getText());
            }
        }
        gui.updateWindow();

        setVisible(false);
    }

    private void cancel ()
    {
        this.setVisible(false);
    }
}
