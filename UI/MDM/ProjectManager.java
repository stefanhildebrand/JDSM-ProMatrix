package UI.MDM;

import SAR.*;
import UI.DSM.*;
import UI.DMM.*;
import Datastructure.*;

import java.nio.file.*;

import java.util.*;

/**
 * Abstract class ProjectManager
 * Verwaltet die verschiedenen Matrizen eines Projektes,
 * repräsentiert damit eine MDM
 * 
 * @author Stefan Hildebrand
 * @version seit 0.6
 */
public class ProjectManager
{
    private Path projectPath;
    private MDM dataContainer;
    private zipHandler zHandler;
    private MDMGUI gui;
    
    private boolean active = false;
    
    private ArrayList<ProjectActivationListener> activationListeners;
    
    private int editRow, editCol;
    
    public ProjectManager (MDMGUI gui)
    {
        this.gui = gui;
        activationListeners = new ArrayList <ProjectActivationListener>();
    }
    
    public Path getPath ()
    {
        return projectPath;
    }
    
    public void setProjectPath(Path projectPath)
    {
        this.projectPath = projectPath;
        zHandler = new zipHandler (this.projectPath);
    }
    
    public MDM getData ()
    {
        if (dataContainer == null)
        {
            dataContainer = zHandler.openProject();
        }
        return dataContainer;
    }
    
    public Matrix getMatrixAt (int row, int col)
    {
        if (row == col) return dataContainer.getDSMs()[col];
        else            return dataContainer.getDMMs()[row][col];
    }
    public String getName (int row, int col)
    {
        return getMatrixAt (row, col).getName();
    }
    
    public int getDomainCount ()
    {
        if (zHandler == null)
        {
            return 0;
        }
        return getData().getDSMs().length;
    }
    
    public void setEntry (int rowIndex, int columnIndex, Matrix entry)
    {
        if (entry instanceof DSM)
        {
            dataContainer.insertDSM(rowIndex, (DSM) entry);
        }
        else
        {
            dataContainer.insertDMM(rowIndex, columnIndex, (DMM) entry);
        }
    }
    
    public void newProject (Path projectPath)
    {
        if (projectPath.toFile().exists())
        {
            projectPath.toFile().delete();
        }
        setProjectPath (projectPath);
        setProjectActive(true);
    }
    public void saveProject()
    {
        zHandler.saveProject(dataContainer, false);
        gui.savedMessage(false);
    }
    public void saveAsProject (Path newPath)
    {
        setProjectPath (newPath);
        setProjectActive(true);
        zHandler.saveAsProject(newPath, dataContainer,true );
        gui.savedMessage(false);
    }
    public void VersionSaveProject ()
    {
        zHandler.saveProject(dataContainer, true);
        gui.savedMessage (true);
    }
    public void openProject (Path projectPath)
    {
        setProjectPath (projectPath);
        dataContainer = zHandler.openProject();
        setProjectActive (true);
        gui.updateWindow();
    }
    
    public void addDomain (String domainName)
    {
        DSM newDSM = new DSM();
        newDSM.setMiscData(new MatrixData (MatrixData.MatrixTypes.DSM));
        newDSM.setName(domainName);
        getData().addDomain (newDSM);

        gui.updateWindow();
    }
    public void swapDomains()
    {
        //TODO
    }
    public void removeDomain ()
    {
        //TODO
    }
    public void resetProject ()
    {
        //TODO
    }
    
    public void editMatrix (int row, int col)
    {
        editRow = row;
        editCol = col;
        if (row == col)
        {
            new DSMGUI(this, getName(row, col), (DSM) getMatrixAt(row, col));
            gui.setEnabled(false);
        }
        else
        {
            new DMMGUI (this, getName(row, col), (DMM) getMatrixAt(row, col));
            gui.setEnabled(false);
        }
    }
    public void endEditMatrix (Matrix matrix)
    {
        setEntry (editRow, editCol, matrix);
        gui.setEnabled (true);
    }
    
    public void setProjectActive (boolean active)
    {
        this.active = active;
        notifyProjectActivationListeners();
    }
    
    public boolean projectActive ()
    {
        return active;
    }
    public void addProjectActivationListener (ProjectActivationListener paListener)
    {
        activationListeners.add (paListener);
        paListener.projectActivated(projectActive());
    }
    private void notifyProjectActivationListeners ()
    {
        for (ProjectActivationListener paListener : activationListeners)
        {
            paListener.projectActivated (projectActive());
        }
    }
    public interface ProjectActivationListener
    {
        public void projectActivated (boolean activated);
    }
    
    public void exit()
    {
        
    }
}
