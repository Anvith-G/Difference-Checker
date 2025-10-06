package com.compare.files.SERVICES;

import com.compare.files.MODELS.DiffRow;

public interface TagRender {
	String openTag(DiffRow.Tag tag);
	String closeTag(DiffRow.Tag tag);

}
