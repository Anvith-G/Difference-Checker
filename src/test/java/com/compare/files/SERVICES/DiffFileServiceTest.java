package com.compare.files.SERVICES;


import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.compare.files.MODELS.DiffRow;



public class DiffFileServiceTest {

    @Test
    public void testGenerateDiffRowsBasic() {
       

        List<String> original = List.of(
            "line1",
            "line2",
            "line3",
            "line  delete"
        );

        List<String> revised = List.of(
            "line1",
            "line2 changed",
            "line3","","line inserted"
            
        );

//        List<DiffRow> diffRows = DiffRowGenerator.generateDiffRows(original, revised);//static
//System.out.println(diffRows);
        // Should have 5 diffRows:
        // line1 equal
        // line2 changed -> change
        // line3 equal
        // "line to delete" -> delete
        // "line to insert" -> insert

//        assertEquals(5, diffRows.size());
//
//        
//        assertEquals(DiffRow.Tag.EQUAL, diffRows.get(0).getTag());
//        assertEquals("line1", diffRows.get(0).getOldLine());
//        assertEquals("line1", diffRows.get(0).getNewLine());
//
//        assertEquals(DiffRow.Tag.CHANGE, diffRows.get(1).getTag());
//        assertEquals("line2", diffRows.get(1).getOldLine());
//        assertEquals("line2 changed", diffRows.get(1).getNewLine());
//
//        assertEquals(DiffRow.Tag.EQUAL, diffRows.get(2).getTag());
//        assertEquals("line3", diffRows.get(2).getOldLine());
//        assertEquals("line3", diffRows.get(2).getNewLine());
//
//        assertEquals(DiffRow.Tag.DELETE, diffRows.get(3).getTag());
//        assertEquals("line to delete", diffRows.get(3).getOldLine());
//        assertEquals("", diffRows.get(3).getNewLine());
//
//        assertEquals(DiffRow.Tag.INSERT, diffRows.get(4).getTag());
//        assertEquals("", diffRows.get(4).getOldLine());
//        assertEquals("line to insert", diffRows.get(4).getNewLine());
    }
}

