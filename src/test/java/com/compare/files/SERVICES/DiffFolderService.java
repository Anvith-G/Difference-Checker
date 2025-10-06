package com.compare.files.SERVICES;


import java.util.HashSet;

import java.util.Set;

public class DiffFolderService {
	public static void main(String args[]) {

		Set<String> leftroot = new HashSet<>();
		leftroot.add("one");
		leftroot.add("two");
		leftroot.add("three");
		
		leftroot.add("five");
		leftroot.add("six");
		Set<String> rightroot = new HashSet<>();
		rightroot.add("one");
		rightroot.add("two");
		rightroot.add("four");	
		rightroot.add("six");

		Set<String> added=new HashSet<>(leftroot);
		added.removeAll(rightroot);
		added.stream().sorted().forEach(System.out::println);

		Set<String> deleted=new HashSet<>(rightroot);
		deleted.removeAll(leftroot);
		deleted.stream().sorted().forEach(System.out::println);
		

		Set<String> same=new HashSet<>(leftroot);
		same.retainAll(rightroot);
		same.stream().sorted().forEach(System.out::println);
	}
}


//need to create Folder Hierarchy