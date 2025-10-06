package com.compare.files;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;

import org.junit.Test;

import com.github.difflib.DiffUtils;
import com.github.difflib.patch.AbstractDelta;

import com.github.difflib.patch.Patch;

public class DiffutilTest {

	@Test
	public static void main(String args[]) throws Exception {
		Path leftpath = Path.of("D:\\Compare\\leftfile.txt");
		Path rightpath = Path.of("D:\\Compare\\rightfile.txt");
		List<String> left = Files.readAllLines(leftpath, StandardCharsets.UTF_8);
		List<String> right = Files.readAllLines(rightpath, StandardCharsets.UTF_8);

		Patch<String> patch = DiffUtils.diff(left, right);

		List<AbstractDelta<String>> patchList = patch.getDeltas();

		for (AbstractDelta<String> d : patchList) {
			System.out.println("type :" + d.getType());
			System.out.println("source line no" + d.getSource().getPosition() + "=" + d.getSource().getLines());
			System.out.println("target line no" + d.getTarget().getPosition() + "=" + d.getTarget().getLines());

		}

	}
}
