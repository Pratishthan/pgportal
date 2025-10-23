function ca()
{
ResourceBundle resource = ResourceBundle.getBundle("portal");
	/// commonVariable.properties file will be in WEB-INF/classess  folder
	String csvFileUploadLocation=resource.getString("csv_file_upload_loc");
	Boolean flag=false;
	File folder = new File(csvFileUploadLocation);
	SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
	Date date = new Date();
	String time = sdf.format(date);
	File listOfFiles = folder.listFiles();
	for (var i = 0; i < listOfFiles.length; i++)
	{
	      if (listOfFiles[i].isFile())
	      {
		    	String f=listOfFiles[i].getName().toString();
		    	if(f.equals(time+".csv"))
	    		{
		    		flag=true;
					break;
	    		}
	    	}
	}
	return flag;
}