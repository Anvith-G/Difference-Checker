package com.compare.files.SERVICES;

import java.util.List;

import com.github.difflib.patch.Patch;

public interface DiffAlgorithm {
	Patch<String> compute(List<String> left, List<String> right);
}