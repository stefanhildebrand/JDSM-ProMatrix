package SAR;

import Util.*;
import Datastructure.*;

import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

import java.util.*;
/**
 * Write a description of class zipManager here.
 * 
 * @author Stefan Hildebrand 
 * @version seit 0.6.1
 */
public class zipHandler
{
    private Path root;
    private ZipFile archive;

    public zipHandler (Path root)
    {
        setPath (root);
    }

    public void cleanOldVersions (boolean cleanMajorVersions)
    {
        zipHandler tempHandler = null;
        try
        {
            tempHandler = new zipHandler(new File (root.toFile().getCanonicalPath() + ".tmp").toPath());
        }
        catch (IOException IOExc)
        {
            if (Conf.getConf().isTesting())
            {
                IOExc.printStackTrace();
            }
        }

        if (cleanMajorVersions)
        {
            tempHandler.saveProject(openProject(), true);
        }
        else
        {
            ZipEntry[] versions = getRootDirectories().toArray(new ZipEntry[0]);
            for (int i = 0; i < versions.length; ++i)
            {
                if (!laterMinorVersionExists (versions, i))
                {
                    tempHandler.saveProject (openProject(versions[i]), true);
                }
            }
        }

        this.root.toFile().delete();

        try
        {
            Files.move (tempHandler.getPath(), this.getPath());
        }
        catch (IOException IOExc)
        {
            if (Conf.getConf().isTesting())
            {
                IOExc.printStackTrace();
            }
        }
        setPath (this.getPath());
        //TODO!!!
    }

    public boolean laterMinorVersionExists (ZipEntry[] versions, int i)
    {
        if (versions.length <= i+1) return false;
        String[] curVersion = versions[i].getName().replaceAll ("@", "").split("\\.");
        String[] nextVersion = versions[i+1].getName().replaceAll("@", "").split("\\.");
        if (Integer.parseInt (curVersion[0]) == Integer.parseInt (nextVersion[0]) && Integer.parseInt (nextVersion[1]) > Integer.parseInt (curVersion[1]))
        {
            return true;
        }
        return false;
    }

    public void saveAsProject (Path newRoot, MDM dataContainer, boolean newVersion)
    {
        try
        {
            Files.copy(root, newRoot, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException IOExc)
        {
            if (Conf.getConf().isTesting())
            {
                IOExc.printStackTrace();
            }
        }
        setPath (newRoot);
        saveProject (dataContainer, newVersion);
    }

    public void setPath (Path root)
    {
        this.root = root;

        try
        {
            if (!root.toFile().exists())
            {
                createArchive();
            }
            archive = new ZipFile (root.toFile());
        }
        catch (IOException IOExc)
        {
            //if (Conf.getConf().isTesting())
            {
                IOExc.printStackTrace();
            }
        }
        catch (AlreadyExistsException AEE)
        {}
    }

    public void createArchive () throws AlreadyExistsException, IOException
    {
        if (root.toFile().exists()) throw new AlreadyExistsException ("Archiv existiert bereits");
        Files.createFile(root);
        ZipOutputStream zipCreate = new ZipOutputStream (new FileOutputStream (root.toFile()));
        String nullVersionName = "@0.0/";
        ZipEntry projectVersion = new ZipEntry (nullVersionName);
        zipCreate.putNextEntry(projectVersion);
        ZipEntry DSMdir = new ZipEntry (nullVersionName + "DSM/");
        zipCreate.putNextEntry(DSMdir);
        ZipEntry DMMdir = new ZipEntry (nullVersionName + "DMM/");
        zipCreate.putNextEntry(DMMdir);
        zipCreate.close();
    }

    public void openArchive () throws NotExistingException, IOException
    {
        if (!root.toFile().exists()) throw new NotExistingException ("Archiv existiert nicht");
        archive = new ZipFile (root.toFile());
    }

    public Path getPath ()
    {
        return root;
    }

    public void saveProject (MDM dataContainer, boolean newVersion)
    {
        String latestVersionName = getLatestVersion().getName();
        int latestMajor = Integer.parseInt(latestVersionName.replaceFirst("@", "").split("\\.")[0]);
        int latestMinor = Integer.parseInt (latestVersionName.replaceFirst("@", "").split("\\.")[1].replaceAll ("/", ""));

        String newVersionName = "@";
        if (newVersion)
        {
            newVersionName += "" + (latestMajor+1) + ".1" + "/";
        }
        else
        {
            newVersionName += "" + latestMajor + "." + (latestMinor+1) + "/";
        }

        DSMSaver dsmSaver = new DSMSaver();
        DMMSaver dmmSaver = new DMMSaver();

        ZipEntry projectVersion = new ZipEntry (newVersionName);
        ZipEntry DSMdir = new ZipEntry (newVersionName + "DSM/");
        ZipEntry DMMdir = new ZipEntry (newVersionName + "DMM/");

        File tempFile = null;

        ZipOutputStream zipStream = null;
        //BufferedWriter bWriter = null;
        BufferedInputStream inStream = null;
        try
        {
            zipStream = new ZipOutputStream (new FileOutputStream (root.toFile()));
            //bWriter = new BufferedWriter (new OutputStreamWriter (zipStream));

            //Verzeichnisstruktur anlegen
            zipStream.putNextEntry (projectVersion);
            zipStream.closeEntry();
            zipStream.putNextEntry (DSMdir);
            zipStream.closeEntry();
            zipStream.putNextEntry (DMMdir);
            zipStream.closeEntry();

            //ArrayList <ZipEntry> DSMdirs = new ArrayList<ZipEntry>();
            for (int i = 0; i < dataContainer.getDSMs().length; ++i)
            {
                //DSMdirs.add(new ZipEntry (DSMdir.getName()+"DSM" + i + "/"));
                zipStream.putNextEntry(new ZipEntry (DSMdir.getName()+"DSM" + i + "/"));
                zipStream.closeEntry();
                zipStream.putNextEntry (new ZipEntry (DSMdir.getName()+"DSM" + i + "/" + "DSM" + i + ".dsm"));

                String[] dsmData = dsmSaver.getSaveString(dataContainer.getDSMs()[i]);
                tempFile = SAR.save (new File (root.toString()+".dsm.tmp"), dsmData);
                inStream = new BufferedInputStream (new FileInputStream (tempFile));
                int av = inStream.available();
                byte[] buffer = new byte[av];
                if (av > 0)
                {
                    inStream.read (buffer, 0 , av);
                }
                zipStream.write (buffer, 0, buffer.length);
                zipStream.closeEntry();
                tempFile.delete();

                ArrayList <DSM> cmList = dataContainer.getClusteredDSMs()[i].List;
                for (DSM cdsm : cmList)
                {
                    String clusterParamCode = "";
                    int powcc = (int) Math.round (cdsm.getMiscData().getPowec()*10);
                    int powdep = (int) Math.round (cdsm.getMiscData().getPowdep()*10);
                    int powbid = (int) Math.round (cdsm.getMiscData().getPowbid()*10);
                    clusterParamCode = ""+powcc+"-"+powdep+"-"+powbid;

                    zipStream.putNextEntry (new ZipEntry (DSMdir.getName()+"DSM" + i + "/" + "DSM" + i + "clustered_" + clusterParamCode + ".dsm"));

                    dsmData = dsmSaver.getSaveString(cdsm);
                    tempFile = SAR.save (new File (root.toString()+".dsm.tmp"), dsmData);
                    inStream = new BufferedInputStream (new FileInputStream (tempFile));
                    av = inStream.available();
                    buffer = new byte[av];
                    if (av > 0)
                    {
                        inStream.read (buffer, 0 , av);
                    }
                    zipStream.write (buffer, 0, buffer.length);

                    /*for (int k = 0; k < dsmData.length; ++k)
                    {
                    bWriter.write(dsmData[k]);
                    }*/
                    zipStream.closeEntry();
                    tempFile.delete();
                }
            }

            for (int i = 0; i < dataContainer.getDMMs().length; ++i)
            {
                for (int y = 1; y < dataContainer.getDMMs()[0].length; ++y)
                {
                    if (dataContainer.getDMMs()[i][y] != null)
                    {
                        zipStream.putNextEntry (new ZipEntry (DMMdir.getName()+"DMM" + i + "-" + y + "/"));
                        zipStream.closeEntry();
                        zipStream.putNextEntry (new ZipEntry (DMMdir.getName()+"DMM" + i + "-" + y + "/" + "DMM" + i + "-" + y + ".dmm"));
                        String[] dmmData = dmmSaver.getSaveString(dataContainer.getDMMs()[i][y]);

                        tempFile = SAR.save (new File (root.toString()+".dmm.tmp"), dmmData);
                        inStream = new BufferedInputStream (new FileInputStream (tempFile));
                        int av = inStream.available();
                        byte[] buffer = new byte[av];
                        if (av > 0)
                        {
                            inStream.read (buffer, 0 , av);
                        }
                        zipStream.write (buffer, 0, buffer.length);

                        /*for (int k = 0; k < dsmData.length; ++k)
                        {
                        bWriter.write(dsmData[k]);
                        }*/
                        zipStream.closeEntry();
                        tempFile.delete();

                        /*for (int k = 0; k < dmmData.length; ++k)
                        {
                            bWriter.write(dmmData[k]);
                        }
                        zipStream.closeEntry();*/
                    }
                }
            }
        }
        catch (IOException IOExc)
        {
            if (Conf.getConf().isTesting()) {IOExc.printStackTrace();}
        }
        finally
        {
            try {if (zipStream != null) {/*bWriter.close();*/ zipStream.close();}}
            catch (IOException IOExc)   {if (Conf.getConf().isTesting()) {IOExc.printStackTrace();}}
        }

        try
        {
            openArchive();
        }
        catch (Exception ex)
        {}
    }

    public MDM openProject ()
    {
        ZipEntry latestVersion = getLatestVersion();
        return openProject (latestVersion);
    }

    public MDM openProject (ZipEntry latestVersion)
    {
        ArrayList <ZipEntry> subDirs = getSubDirectories (latestVersion);

        //DSM
        ZipEntry DSMdir = archive.getEntry(latestVersion.getName() + "DSM/");
        ZipEntry DMMdir = archive.getEntry(latestVersion.getName() + "DMM/");

        //DSM1, DSM2, ...

        ArrayList <ZipEntry> DSMdirs = getSubDirectories(DSMdir);
        System.out.println ("DSMdirs.size():\t" + DSMdirs.size());
        //DMM1-1, DMM1-2, ...
        ArrayList <ZipEntry> DMMdirs = getSubDirectories(DMMdir);

        MDM pmContainer = new MDM(DSMdirs.size());

        Opener dsmOpener = new Opener();
        DMMOpener dmmOpener = new DMMOpener();

        for (ZipEntry dsmDir : DSMdirs)
        {
            ArrayList<ZipEntry> dsmEntries = getSubEntries (dsmDir);

            System.out.println (dsmDir.getName());
            int index = Integer.parseInt(dsmDir.getName().split("/")[2].replaceAll("DSM", ""));
            for (ZipEntry DSMEntry : dsmEntries)
            {
                if (DSMEntry.getName().endsWith(".dsm"))
                {
                    String[] DSMFileContent = extractFile (archive, DSMEntry);
                    DSM dsm = dsmOpener.openMatrix(DSMFileContent);
                    if (!DSMEntry.getName().contains("clustered"))
                    {
                        pmContainer.insertDSM(index, dsm);
                    }
                    else
                    {
                        pmContainer.insertClusteredDSM(index, dsm);
                        //TODO : Dekodieren der Cluster-Parameter-Informationen!!!
                    }
                }
            }
        }
        for (ZipEntry dmmDir : DMMdirs)
        {
            ArrayList<ZipEntry> dmmEntries = getSubEntries (dmmDir);

            int indexRow = Integer.parseInt(dmmDir.getName().split("/")[2].replaceAll("DMM", "").split("-")[0]);
            int indexCol = Integer.parseInt(dmmDir.getName().split("/")[2].replaceAll("DMM", "").split("-")[1]);
            for (ZipEntry DMMEntry : dmmEntries)
            {
                if (DMMEntry.getName().endsWith(".dmm"))
                {
                    String[] DMMFileContent = extractFile (archive, DMMEntry);
                    DMM dmm = dmmOpener.openMatrix(DMMFileContent);
                    pmContainer.insertDMM(indexRow, indexCol, dmm);
                }
            }
        }

        return pmContainer;
    }

    public String[] extractFile (ZipFile zipFile, ZipEntry entry)
    {
        ArrayList<String> content = new ArrayList<String>();
        InputStream inStream = null;
        BufferedReader bReader = null;
        try {
            inStream = zipFile.getInputStream(entry);
            bReader = new BufferedReader (new InputStreamReader (inStream));
            String line = null;
            while ((line = bReader.readLine()) != null) {
                content.add(line);
            }
        }
        catch (IOException IOExc) { IOExc.printStackTrace(); }
        finally {
            try { if (bReader != null) bReader.close(); }
            catch (IOException IOExc) { IOExc.printStackTrace(); }
        }

        return content.toArray(new String[0]);
    }

    public ZipEntry getLatestVersion ()
    {
        int latestMajor = -1;
        int latestMinor = -1;
        ZipEntry latestEntry = null;
        ArrayList <ZipEntry> versions = getRootDirectories();
        for (ZipEntry version : versions)
        {
            String vName = version.getName();
            String vStr = vName.replaceFirst("@", "").split("\\.")[0];
            String mStr = vName.replaceFirst("@", "").split("\\.")[1].replaceAll ("/", "");
            if (Integer.parseInt(vStr) > latestMajor)
            {
                latestMajor = Integer.parseInt(vStr);
                latestMinor = 0;
                latestEntry = version;
            }
            if (Integer.parseInt (mStr) > latestMinor)
            {
                latestMinor = Integer.parseInt (mStr);
                latestEntry = version;
            }
        }
        return latestEntry;
    }

    public ArrayList <ZipEntry> getRootDirectories ()
    {
        //System.out.println ("archive == null:\t");
        //System.out.println (archive == null);
        Enumeration <? extends ZipEntry> entries = archive.entries();
        ArrayList <ZipEntry> directories = new ArrayList <ZipEntry>();

        for (; entries.hasMoreElements(); )
        {
            ZipEntry entry = entries.nextElement();
            if (entry.isDirectory() && entry.getName().split("/").length == 1)
            {
                if (Conf.getConf().isTesting())
                {
                    System.out.println ("Zip-Dir (subroot) found:\t " + entry.getName());
                }
                directories.add(entry);
            }
        }
        return directories;
    }

    public ArrayList <ZipEntry> getSubDirectories (ZipEntry directory)
    {
        Enumeration <? extends ZipEntry> entries = archive.entries();
        ArrayList <ZipEntry> directories = new ArrayList <ZipEntry>();

        for (; entries.hasMoreElements(); )
        {
            ZipEntry entry = entries.nextElement();
            if (entry.isDirectory() 
            && entry.getName().
            startsWith (directory.getName()) 
            && !entry.getName().equals(directory.getName()))
            {
                System.out.println ("Zip-Dir (subdir) found:\t " + entry.getName());
                directories.add(entry);
            }
        }
        return directories;
    }

    public ArrayList <ZipEntry> getSubEntries (ZipEntry directory)
    {
        Enumeration <? extends ZipEntry> entries = archive.entries();
        ArrayList <ZipEntry> subEntries = new ArrayList <ZipEntry>();

        for (; entries.hasMoreElements(); )
        {
            ZipEntry entry = entries.nextElement();
            if (!entry.isDirectory() && entry.getName().startsWith (directory.getName()))
            {
                System.out.println ("Zip-Entry (subentry) found:\t " + entry.getName());
                subEntries.add(entry);
            }
        }
        return subEntries;
    }

    public static class AlreadyExistsException extends Exception
    {
        public AlreadyExistsException (String msg)
        {
            super (msg);
        }
    }
    public static class NotExistingException extends Exception
    {
        public NotExistingException (String msg)
        {
            super (msg);
        }
    }

    public static MDM test (String path) throws Exception
    {
        zipHandler zMan = new zipHandler (Paths.get(path));
        zMan.getSubEntries(zMan.getSubDirectories(zMan.getRootDirectories().get(1)).get(0));
        return zMan.openProject();
    }
}
