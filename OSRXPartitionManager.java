package osrxinstall;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import osrxinstall.OSRXInstaller.DiskInfo;

public class OSRXPartitionManager {

    private static String diskName;
    private static partdata[] partitions;

    public static partdata[] getPartitionsOfDisk(String dsk)
    {
    	diskName = dsk;
    	partitions = fetchPartitions();
    	return partitions;
    }
    
    public static partdata[] getAllPartitions()
    {
    	List<DiskInfo> disklist = OSRXInstaller.getAvailableDisksV4();
    	String[] diskpaths = new String[disklist.size()]; //array in which the disklist will have the partition paths filtered into
    	
    	for(int i=0; i<disklist.size(); i++)
    		diskpaths[i] = disklist.get(i).getPath();
    	
    	//load disk partitions into one big vector to then be filtered
    	Vector<partdata> unfilteredparts = new Vector<partdata>();
    	for(String dsk : diskpaths)
    	{
    		partdata[] tempparts = getPartitionsOfDisk(dsk);
    		for(partdata temppart : tempparts)
    			unfilteredparts.add(temppart);
    	}
    	
    	//load disk partitions from the big vector to the partitions array
    	partitions = new partdata[unfilteredparts.size()];
    	for(int i=0; i<unfilteredparts.size(); i++)
    		partitions[i] = unfilteredparts.get(i);
    	
    	return partitions;
    }
    
    //very inefficient but works fine
    public static partdata[] getPartitionsByFormat(String format)
    {
    	partitions = getAllPartitions();
    	
    	//filter out the partitions and put them into a vector
    	Vector<partdata> parts = new Vector<partdata>(); 
    	for(partdata part : partitions)
    		if(part.getFormat().toUpperCase().contains(format.toUpperCase()))
    			if(part.format.toUpperCase().contains(format.toUpperCase()))
    				parts.add(part);
    				
    	
    	//convert vector to array
    	partdata[] finalparts = new partdata[parts.size()];
    	for(int i=0; i<parts.size();i++)
    		finalparts[i] = parts.get(i);
    	
    	return finalparts;
    }
    
    public static class partdata {
        private String path;
        private String size;
        private String name;
        private String format;

        public partdata(String path, String size, String name, String format) {
            this.path = path;
            this.size = size;
            this.name = name;
            this.format = format;
        }

        public String getPath() { return path; }
        public String getSize() { return size; }
        public String getName() { return name; }
        public String getFormat() { return format; }

        @Override
        public String toString() {
        	if(name.length() == 0)
        		name = "No name ";
            return name + " [" + path + "] " + " '(" + size + "') [" + format + "]";
        }
    }

    public OSRXPartitionManager(String diskName) {
        this.diskName = diskName;
        this.partitions = fetchPartitions();
    }

    private static partdata[] fetchPartitions() {
        // Using lsblk with -P (export format) to prevent fields with spaces from breaking the parsing
        List<String> command = List.of("lsblk", "-P", "-o", "PATH,SIZE,LABEL,FSTYPE", diskName);
        List<String> outputLines = OSRXInstaller.runCommandLST(command);
        
        List<partdata> partitionList = new ArrayList<>();
        boolean isFirstLine = true; //first line represents the disk itself, not its partitions

        for (String line : outputLines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }

            //skip the first entry because lsblk returns the parent disk info first
            if (isFirstLine) {
                isFirstLine = false;
                continue;
            }

            String path = extractValue(line, "PATH");
            String size = extractValue(line, "SIZE");
            String name = extractValue(line, "LABEL");
            String format = extractValue(line, "FSTYPE");

            partitionList.add(new partdata(path, size, name, format));
        }

        return partitionList.toArray(new partdata[0]);
    }

    private static String extractValue(String line, String key) {
        Pattern pattern = Pattern.compile(key + "=\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(line);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    //getters (riveting stuff)
    public partdata[] getPartitions() {
        return partitions;
    }

    public String getDiskName() {
        return diskName;
    }
}