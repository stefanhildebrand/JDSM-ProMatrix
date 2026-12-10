package Datastructure;

import java.util.*;
/**
 * Write a description of class dh here.
 * 
 * @author Stefan Hildebrand
 * @version seit 0.6.2
 */

public class MDM
{
    private DSM[] DSMs;
    private MatrixArrayList[] clusteredDSMs;
    private DMM[][] DMMs;

    public MDM(int dsmCount)
    {
        DSMs = new DSM[dsmCount];
        clusteredDSMs = new MatrixArrayList[dsmCount];
        for (int i = 0; i < dsmCount; ++i)
        {
            clusteredDSMs[i] = new MatrixArrayList();
            clusteredDSMs[i].List = new ArrayList<DSM>();
        }
        DMMs = new DMM[dsmCount][dsmCount];
    }

    public void insertDSM (int index, DSM dsm)
    {
        DSMs[index] = dsm;
    }
    
    public void addDomain (DSM dsm)
    {
        DSM[] tempDSMs = new DSM[DSMs.length + 1];
        MatrixArrayList[] tempCDSMs = new MatrixArrayList[DSMs.length+1];
        for (int i = 0; i < DSMs.length; ++i)
        {
            tempDSMs[i] = DSMs[i];
            tempCDSMs[i] = clusteredDSMs[i];
        }
        tempDSMs[DSMs.length] = dsm;
        tempCDSMs[DSMs.length] = new MatrixArrayList ();
        tempCDSMs[DSMs.length].List = new ArrayList<DSM>();
        DSMs = tempDSMs;
        clusteredDSMs = tempCDSMs;
        
        DMM[][] tempDMMs = new DMM[DSMs.length][DSMs.length];
        for (int x = 0; x < DMMs.length; ++x)
        {
            if (DMMs[0].length - 1 >= 0) System.arraycopy(DMMs[x], 1, tempDMMs[x], 1, DMMs[0].length - 1);
        }
        DMMs = tempDMMs;

        for (int i = 0; i < DSMs.length; i++){
            insertDMM(DSMs.length -1, i, new DMM(DSMs[i], DSMs[DSMs.length-1]));
            insertDMM(i, DSMs.length -1, new DMM(DSMs[DSMs.length-1], DSMs[i]));
        }
    }

    public void insertClusteredDSM (int index, DSM dsm)
    {
        if (clusteredDSMs[index] == null)
        {
            clusteredDSMs[index] = new MatrixArrayList();
            clusteredDSMs[index].List = new ArrayList<DSM>();
        }
        clusteredDSMs[index].List.add(dsm);
    }

    public void insertDMM (int rowIndex, int colIndex, DMM dmm)
    {
        DMMs[rowIndex][colIndex] = dmm;
        if (!getDSMs()[rowIndex].dmmsInLines.contains(dmm)) { getDSMs()[rowIndex].dmmsInLines.add(dmm);}
        if (!getDSMs()[colIndex].dmmsInCols.contains(dmm)) { getDSMs()[colIndex].dmmsInCols.add(dmm); }
        dmm.dsmInCols = getDSMs()[colIndex];
        dmm.dsmInLines = getDSMs()[rowIndex];
        dmm.setMiscData(new MatrixData(MatrixData.MatrixTypes.DMM));
        dmm.getMiscData().setName(dmm.dsmInCols.getName() + " -- " + dmm.dsmInLines.getName());
    }

    public DSM[] getDSMs ()
    {
        return DSMs;
    }

    public DMM[][] getDMMs ()
    {
        return DMMs;
    }

    public MatrixArrayList[] getClusteredDSMs()
    {
        return clusteredDSMs;
    }
    
    public static class MatrixArrayList
    {
        public ArrayList<DSM> List;
    }

}