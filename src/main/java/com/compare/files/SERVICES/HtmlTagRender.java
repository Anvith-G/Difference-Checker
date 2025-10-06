package com.compare.files.SERVICES;

import com.compare.files.MODELS.DiffRow.Tag;

public class HtmlTagRender implements TagRender{

	@Override
	public String openTag(Tag tag) {
		switch(tag) {
			case INSERT:
				return "<span class=\"ins\">";
			case DELETE:
				return "<span class=\"del\">";	
				
			default:
				break;
		}
		return "<span class=\"ins\">";
	}

	@Override
	public String closeTag(Tag tag) {
		// TODO Auto-generated method stub
		return null;
	}

}
