package com.compare.files.SERVICES;

import java.util.ArrayList;
import java.util.List;

import com.compare.files.MODELS.DiffRow;

public final class NoopInlineDiffer implements InlineDiffer {

	private final TagRender oldTag;
	private final TagRender newTag;

	public NoopInlineDiffer(TagRender oldTag, TagRender newTag) {
		this.oldTag = oldTag;
		this.newTag = newTag;
	}

	private static final class InlinePair {
		final String leftHtml, rightHtml;

		InlinePair(String l, String r) {
			this.leftHtml = l;
			this.rightHtml = r;
		}
	}

	@Override
	public List<DiffRow> diff(List<String> leftLines, List<String> rightLines) {// implemented interface method
		String leftJoined = String.join("\n", leftLines);
		String rightJoined = String.join("\n", rightLines);

		List<String> A = splitChars(leftJoined);
		List<String> B = splitChars(rightJoined);

		InlinePair p = lcsInlineWrap(A, B);
		String[] L = p.leftHtml.split("\n", -1);
		String[] R = p.rightHtml.split("\n", -1);

		List<DiffRow> rows = new ArrayList<>();
		int n = Math.max(L.length, R.length);
		for (int i = 0; i < n; i++) {
			rows.add(new DiffRow(DiffRow.Tag.CHANGE, i < L.length ? L[i] : "", i < R.length ? R[i] : ""));
		}
		return rows;

	}

	private InlinePair lcsInlineWrap(List<String> A, List<String> B) {// main lcs using dp
		int n = A.size(), m = B.size();
		int dp[][] = new int[n + 1][m + 1];
		for (int i = n - 1; i >= 0; i--) {
			for (int j = m - 1; j >= 0; j--) {
				if (A.get(i).equals(B.get(j))) {
					dp[i][j] = dp[i + 1][j] + 1;
				} else {
					dp[i][j] = Math.max(dp[i + 1][j], dp[i][j + 1]);
				}
			}
		}
		StringBuilder L = new StringBuilder();
		StringBuilder R = new StringBuilder();
		int i = 0, j = 0;

		while (i < n || j < m) {
			if (i < n && j < m && A.get(i).equals(B.get(j))) {
				L.append(A.get(i));
				R.append(B.get(j));
				i++;
				j++;
			} else if (j < m && (i == n || dp[i][j + 1] >= dp[i + 1][j])) {
				String tok = B.get(j++);
				R.append(newTag.openTag(DiffRow.Tag.INSERT)).append(tok).append(newTag.closeTag(DiffRow.Tag.INSERT));
			} else {
				String tok = A.get(i++);
				L.append(oldTag.openTag(DiffRow.Tag.DELETE)).append(tok).append(oldTag.closeTag(DiffRow.Tag.DELETE));
			}
		}
		return new InlinePair(L.toString(), R.toString());

		// lcs

		// method 1
		// o(nm) for array initialization and o(n+m) for backtracking--time
		// o(nm) and o(min(nm)) --space
	}

	private static List<String> splitChars(String s) {
		List<String> out = new ArrayList<>(s.length());
		for (int k = 0; k < s.length(); k++)
			out.add(String.valueOf(s.charAt(k)));
		return out;
	}

}
