package UI.DSM;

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
public class QuickRelationEditor extends JFrame
{
    private DSM dsm;
    private DSMGUI DSMGUI;
    private int elemIndex;

    private final int lineHeight = 50;

    private JLabel elementName;
    private JTabbedPane togglePane;

    private JPanel clientHeadings;
    private JLabel clientPartnerElem;
    private JLabel clientValue;
    private JLabel clientRelation;
    private JLabel clientDescription;

    private JPanel patronHeadings;
    private JLabel patronPartnerElem;
    private JLabel patronValue;
    private JLabel patronRelation;
    private JLabel patronDescription;

    private JPanel clientPanel;
    private JPanel clientContainer;
    private JPanel[] clientLines;
    private JLabel[] clientElements;
    private RelationComboBox[] clientValueSelectors;
    private JTextField[] clientRelationNames;
    private JTextArea[] clientDescriptions;

    private JPanel patronPanel;
    private JPanel patronContainer;
    private JPanel[] patronLines;
    private JLabel[] patronElements;
    private RelationComboBox[] patronValueSelectors;
    private JTextField[] patronRelationNames;
    private JTextArea[] patronDescriptions;

    private ElementEditor elementPanel;
    
    private JPanel buttonBand;
    private JIconButton okButton;
    private JIconButton cancelButton;

    public QuickRelationEditor (DSMGUI DSMGUI, DSM dsm, int elemIndex)
    {
        this.DSMGUI = DSMGUI;
        this.dsm = dsm;
        this.elemIndex = elemIndex;

        initClientHeadings();
        initPatronHeadings();
        initClientPanel();
        initPatronPanel();
        initButtonBand();
        initWindow();
    }

    private void initClientHeadings()
    { 
        clientPartnerElem = new JLabel ("<html><h5>PartnerElement</h5></html>", SwingConstants.CENTER);
        clientValue = new JLabel ("<html><h5>Wert</h5></html>", SwingConstants.CENTER);
        clientRelation = new JLabel ("<html><h5>Beziehung</h5></html>", SwingConstants.CENTER);
        clientDescription = new JLabel ("<html><h5>Beschreibung</h5></html>", SwingConstants.CENTER);

        clientHeadings = new JPanel();
        clientHeadings.setLayout (null);

        int lineHeight = 30;

        clientHeadings.add (clientPartnerElem);
        clientPartnerElem.setBounds (5, 0/*+i*lineHeight*/, 150, lineHeight);
        clientPartnerElem.setPreferredSize(new Dimension(150, lineHeight));

        clientHeadings.add (clientValue);
        clientValue.setBounds (170, 0/*+i*lineHeight*/, 100, lineHeight);
        clientValue.setPreferredSize (new Dimension (100, lineHeight));

        clientHeadings.add (clientRelation);
        clientRelation.setBounds (285, 0/*+i*lineHeight*/, 120, lineHeight);
        clientRelation.setPreferredSize(new Dimension (120, lineHeight));

        clientHeadings.add (clientDescription);
        clientDescription.setBounds (420, 0/*+i*lineHeight*/, 160, lineHeight);
        clientDescription.setPreferredSize(new Dimension (160, lineHeight));

        clientHeadings.setPreferredSize (new Dimension (600, lineHeight));
    }

    private void initPatronHeadings()
    { 
        patronPartnerElem = new JLabel ("<html><h5>PartnerElement</h5></html>", SwingConstants.CENTER);
        patronValue = new JLabel ("<html><h5>Wert</h5></html>", SwingConstants.CENTER);
        patronRelation = new JLabel ("<html><h5>Beziehung</h5></html>", SwingConstants.CENTER);
        patronDescription = new JLabel ("<html><h5>Beschreibung</h5></html>", SwingConstants.CENTER);

        patronHeadings = new JPanel();
        patronHeadings.setLayout (null);

        int lineHeight = 30;

        patronHeadings.add (patronPartnerElem);
        patronPartnerElem.setBounds (5, 0/*+i*lineHeight*/, 150, lineHeight);
        patronPartnerElem.setPreferredSize(new Dimension(150, lineHeight));

        patronHeadings.add (patronValue);
        patronValue.setBounds (170, 0/*+i*lineHeight*/, 100, lineHeight);
        patronValue.setPreferredSize (new Dimension (100, lineHeight));

        patronHeadings.add (patronRelation);
        patronRelation.setBounds (285, 0/*+i*lineHeight*/, 120, lineHeight);
        patronRelation.setPreferredSize(new Dimension (120, lineHeight));

        patronHeadings.add (patronDescription);
        patronDescription.setBounds (420, 0/*+i*lineHeight*/, 160, lineHeight);
        patronDescription.setPreferredSize(new Dimension (160, lineHeight));

        patronHeadings.setPreferredSize (new Dimension (600, lineHeight));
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
        elementPanel = new ElementEditor (dsm.getElementInLine(elemIndex), null, true);
        
        elementName = new JLabel ("<html><h1>Element: " + dsm.getElementInLine(elemIndex).getName() + "</h1></html>");

        togglePane = new JTabbedPane (JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        togglePane.addTab ("Element " + dsm.getElementInLine(elemIndex).getName(), new JScrollPane(elementPanel));
        togglePane.addTab ("h\u00e4ngt ab von", patronPanel);
        togglePane.addTab ("beeinflusst", clientPanel);

        this.setLayout (new BorderLayout());
        this.add (elementName, BorderLayout.PAGE_START);
        this.add (togglePane, BorderLayout.CENTER);
        this.add (buttonBand, BorderLayout.PAGE_END);

        pack();
        setBounds (20, 20, 640, 800);
        setLocationRelativeTo(getParent());
        setTitle ("QuickRelationEditor  " + dsm.getElementInLine(elemIndex).getName());
        
        setVisible(true);
    }

    private void initClientPanel ()
    {
        clientPanel = new JPanel();
        clientContainer = new JPanel();
        int dimension = dsm.getElements().length;

        clientLines = new JPanel[dimension];

        clientElements = new JLabel[dimension];
        clientValueSelectors = new RelationComboBox[dimension];
        clientRelationNames = new JTextField[dimension];
        clientDescriptions = new JTextArea[dimension];

        clientContainer.setLayout (null);

        for (int i = 0; i < dimension; ++i)
        {
            if (i == elemIndex)
            {
                //do Something do signal the matching
            }
            else
            {
                clientElements[i] = new JLabel ("<html>"+ dsm.getElementInLine(i).getName()+/*"<br>"+matrix.getElement(i).getResponsible().getInitials()+*/"</html>");
                if (dsm.getElementInLine(i).getInterfaceDriver())
                {
                    Color iDriverColor = Color.decode ("#" + Conf.getConf().getEntry("iDriverTextColor"));
                    clientElements[i].setBorder(BorderFactory.createLineBorder(iDriverColor, Conf.getConf().getIntEntry("BorderThickness")));
                }
                clientValueSelectors[i] = new RelationComboBox (Util.sortByDoubleName(Conf.getConf().getValues()), Util.indexFromValue(Conf.getConf().getValues(), dsm.getEntry(i, elemIndex).getValue()), dsm.getElementInLine(elemIndex), dsm.getElementInLine(i), true);
                clientValueSelectors[i].update ();

                clientRelationNames[i] = new JTextField (dsm.getEntry(i, elemIndex).getName());

                clientDescriptions[i] = new JTextArea (dsm.getEntry(i, elemIndex).getDescription());
                clientDescriptions[i].setLineWrap(true);
                clientDescriptions[i].setWrapStyleWord(true);

                clientLines[i] = new JPanel();
                clientLines[i].setLayout(null);

                clientLines[i].add (clientElements[i]);
                clientElements[i].setBounds (5, 0/*+i*lineHeight*/, 150, lineHeight);
                clientElements[i].setPreferredSize(new Dimension(150, lineHeight));
                clientLines[i].add (clientValueSelectors[i]);

                clientValueSelectors[i].setBounds (170, 0/*+i*lineHeight*/, 100, lineHeight);
                clientValueSelectors[i].setPreferredSize (new Dimension (100, lineHeight));
                clientLines[i].add (clientRelationNames[i]);

                clientRelationNames[i].setBounds (285, 0/*+i*lineHeight*/, 120, lineHeight);
                clientRelationNames[i].setPreferredSize(new Dimension (120, lineHeight));

                JScrollPane descriptScroller = new JScrollPane (clientDescriptions[i]);
                clientLines[i].add (descriptScroller);
                descriptScroller.setBounds (420, 0/*+i*lineHeight*/, 160, lineHeight);
                descriptScroller.setPreferredSize(new Dimension (160, lineHeight));

                clientContainer.add (clientLines[i]);
                clientLines[i].setBounds (5, (5+i*(lineHeight+10)), 6000, lineHeight+5);
            }
        }
        //TODO!!!

        clientContainer.setSize (550, (dimension+1)*(lineHeight+10));
        clientContainer.setPreferredSize(new Dimension (610, (dimension+1)*(lineHeight+10)));

        JScrollPane clientScroller = new JScrollPane (clientContainer, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        clientPanel.setLayout (new BorderLayout());
        clientPanel.add(clientHeadings, BorderLayout.PAGE_START);
        clientPanel.add (clientScroller, BorderLayout.CENTER);
    }

    

    private void initPatronPanel()
    {
        patronPanel = new JPanel();
        patronContainer = new JPanel();
        int dimension = dsm.getElements().length;

        patronLines = new JPanel[dimension];

        patronElements = new JLabel[dimension];
        patronValueSelectors = new RelationComboBox[dimension];
        patronRelationNames = new JTextField[dimension];
        patronDescriptions = new JTextArea[dimension];

        patronContainer.setLayout (null);

        for (int i = 0; i < dimension; ++i)
        {
            if (i == elemIndex)
            {
                //do Something do signal the matching
            }
            else
            {
                patronElements[i] = new JLabel ("<html>"+ dsm.getElementInLine(i).getName()+/*"<br>"+matrix.getElement(i).getResponsible().getInitials()+*/"</html>");
                if (dsm.getElementInLine(i).getInterfaceDriver())
                {
                    Color iDriverColor = Color.decode ("#" + Conf.getConf().getEntry("iDriverTextColor"));
                    patronElements[i].setBorder(BorderFactory.createLineBorder(iDriverColor, Conf.getConf().getIntEntry("BorderThickness")));
                }

                patronValueSelectors[i] = new RelationComboBox (Util.sortByDoubleName(Conf.getConf().getValues()), Util.indexFromValue(Conf.getConf().getValues(), dsm.getEntry(elemIndex, i).getValue()), dsm.getElementInLine(i), dsm.getElementInLine(elemIndex), true);
                patronValueSelectors[i].update();//(elemIndex, i, patronValueSelectors[i]);
                //patronValueSelectors[i].addActionListener (new ComboBoxUpdateListener (elemIndex, i, patronValueSelectors[i]));
                
                
                patronRelationNames[i] = new JTextField (dsm.getEntry(elemIndex, i).getName());
                patronDescriptions[i] = new JTextArea (dsm.getEntry(elemIndex, i).getDescription());
                patronDescriptions[i].setLineWrap(true);
                patronDescriptions[i].setWrapStyleWord(true);

                patronLines[i] = new JPanel();
                patronLines[i].setLayout(null);

                patronLines[i].add (patronElements[i]);
                patronElements[i].setBounds (5, 0/*+i*lineHeight*/, 150, lineHeight);
                patronElements[i].setPreferredSize(new Dimension(150, lineHeight));
                patronLines[i].add (patronValueSelectors[i]);

                patronValueSelectors[i].setBounds (170, 0/*+i*lineHeight*/, 100, lineHeight);
                patronValueSelectors[i].setPreferredSize (new Dimension (100, lineHeight));
                patronLines[i].add (patronRelationNames[i]);

                patronRelationNames[i].setBounds (285, 0/*+i*lineHeight*/, 120, lineHeight);
                patronRelationNames[i].setPreferredSize(new Dimension (120, lineHeight));

                JScrollPane descriptScroller = new JScrollPane (patronDescriptions[i]);
                patronLines[i].add (descriptScroller);
                descriptScroller.setBounds (420, 0/*+i*lineHeight*/, 160, lineHeight);
                descriptScroller.setPreferredSize(new Dimension (160, lineHeight));

                patronContainer.add (patronLines[i]);
                patronLines[i].setBounds (5, (5+i*(lineHeight+10)), 600, lineHeight+5);
            }
        }
        //TODO!!!

        patronContainer.setSize (550, (dimension+1)*(lineHeight+10));
        patronContainer.setPreferredSize(new Dimension (610, (dimension+1)*(lineHeight+10)));

        JScrollPane patronScroller = new JScrollPane (patronContainer, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        patronPanel.setLayout (new BorderLayout());
        patronPanel.add(patronHeadings, BorderLayout.PAGE_START);
        patronPanel.add (patronScroller, BorderLayout.CENTER);
    }

    private void finish ()
    {
        elementPanel.finish();
        
        int dimension = dsm.getElements().length;
        for (int i = 0; i < dimension; ++i)
        {
            if (i == elemIndex)
            {
                //TODO
            }
            else
            {
                MatrixEntry clientRel = dsm.getEntry(i, elemIndex);
                clientRel.setValue(clientValueSelectors[i].getRelationValue());
                clientRel.setName(clientRelationNames[i].getText());
                clientRel.setDescription(clientDescriptions[i].getText());

                MatrixEntry patronRel = dsm.getEntry(elemIndex, i);
                patronRel.setValue(patronValueSelectors[i].getRelationValue());
                patronRel.setName(patronRelationNames[i].getText());

                patronRel.setDescription(patronDescriptions[i].getText());
            }
        }
        DSMGUI.updateWindow();


        setVisible(false);
    }

    private void cancel ()
    {
        this.setVisible(false);
    }
}
