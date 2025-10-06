package com.compare.files.SERVICES;

import java.util.List;

import com.github.difflib.DiffUtils;
import com.github.difflib.patch.Patch;

public final class DiffUtilsAlgorithm implements DiffAlgorithm {
	@Override
	public Patch<String> compute(List<String> left, List<String> right) {
		return DiffUtils.diff(left, right);
	}
}