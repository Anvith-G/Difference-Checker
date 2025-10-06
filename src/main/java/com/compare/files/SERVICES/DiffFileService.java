package com.compare.files.SERVICES;

import com.compare.files.MODELS.DiffRow;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class DiffFileService {

    public static record DiffRowView(String leftHtml, String rightHtml, String cssClass) {}
    public static record DiffViewModel(String leftName, String rightName, List<DiffRowView> rows) {}
    
    
    public List<String> readLines(MultipartFile file) throws IOException {
        List<String> readOut = new ArrayList<>();
        try (BufferedReader bfreader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            for (String line; (line = bfreader.readLine()) != null; ) 
            	readOut.add(line);
        }
       
        return readOut;
        
    }
    
    

   
    
    
 
    public DiffViewModel diffFiles(MultipartFile left, MultipartFile right) throws IOException {
    	List<String> leftLines = readLines(left);
    	List<String> rightLines = readLines(right);
    	DiffRowGenerator gen = new DiffRowGenerator.Builder()
    		    .showInlineDiffs(true)
    		  
    		    .build();
    	List<DiffRow> diffRows = gen.generateDiffRows(leftLines, rightLines);// stores out need 
		// System.out.println("--------------------------------------------");
				List<DiffRowView> rows = new ArrayList<>(diffRows.size());
    	for (DiffRow r : diffRows) {
    			String css = switch (r.getTag()) {
    				case EQUAL  -> "ctx";
    				case INSERT -> "ins";
    				case DELETE -> "del";
    				case CHANGE -> "chg";
    			};
    			rows.add(new DiffRowView(r.getOldLine(), r.getNewLine(), css));
    	}

    	String leftName =  "left.txt";
    	String rightName ="right.txt";
    	for(DiffRowView i :rows){
			System.out.println(i);// prints out
		}

    	return new DiffViewModel(leftName, rightName, rows);
		

    	
    }

    


   
}
