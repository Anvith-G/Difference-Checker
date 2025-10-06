package com.compare.files.MODELS;

import java.util.Objects;

public class DiffRow {

	public enum Tag {
		EQUAL, INSERT, DELETE, CHANGE
	}

	private Tag tag;
	private final String oldLine;
	private final String newLine;
	// constructor,getters,equals and hashcode
	public DiffRow(Tag tag, String oldLine, String newLine) {
		super();
		this.tag = tag;
		this.oldLine = oldLine;
		this.newLine = newLine;
	}
	public Tag getTag() {
		return tag;
	}
	
	public void setTag(Tag tag) {
		this.tag = tag;
	}
	public String getOldLine() {
		return oldLine;
	}
	public String getNewLine() {
		return newLine;
	}
	@Override
	public String toString() {
		return "[" + tag + ", oldLine=" + oldLine + ", newLine=" + newLine + "]";
	}
	@Override
	public int hashCode() {
		return Objects.hash(newLine, oldLine, tag);
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DiffRow other = (DiffRow) obj;
		return Objects.equals(newLine, other.newLine) && Objects.equals(oldLine, other.oldLine) && tag == other.tag;
	}
	
}
