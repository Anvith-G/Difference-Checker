package com.compare.files.SERVICES;

import java.util.List;

import com.compare.files.MODELS.DiffRow;

public interface InlineDiffer {
	List<DiffRow> diff(List<String> leftlines, List<String> rightlines);
}