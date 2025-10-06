package com.compare.files;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

public final class Myersalg {

	public enum Op {
		EQUAL, DELETE, INSERT
	}

	public static final class Edit<T> {
		public final Op op;
		public final List<T> data;

		public Edit(Op op, List<T> data) {
			this.op = Objects.requireNonNull(op, "op");
			this.data = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(data, "data")));
		}

		@Override
		public String toString() {
			return op + ": " + data;
		}
	}

	public static <T> List<Edit<T>> diff(List<T> a, List<T> b) {
		return diff(a, b, Objects::equals);
	}

	public static <T> List<Edit<T>> diff(List<T> a, List<T> b, BiPredicate<T, T> equalizer) {
		Objects.requireNonNull(a, "a");
		Objects.requireNonNull(b, "b");
		Objects.requireNonNull(equalizer, "equalizer");

		final int N = a.size();
		final int M = b.size();
		final int max = N + M;

		final List<int[]> trace = new ArrayList<>(max + 1);
		final int offset = max;
		int[] V = new int[2 * max + 1];

		int D;
		search: for (D = 0; D <= max; D++) {
			int[] Vd = V.clone();
			trace.add(Vd);
			for (int k = -D; k <= D; k += 2) {
				int x;
				if (k == -D || (k != D && V[offset + k - 1] < V[offset + k + 1])) {
					x = V[offset + k + 1]; // down: insert
				} else {
					x = V[offset + k - 1] + 1; // right: delete
				}
				int y = x - k;
				while (x < N && y < M && equalizer.test(a.get(x), b.get(y))) {
					x++;
					y++;
				}
				V[offset + k] = x;
				if (x >= N && y >= M)
					break search;
			}
		}

		List<Edit<T>> rev = new ArrayList<>();
		int x = a.size(), y = b.size();

		for (int d = trace.size() - 1; d >= 0; d--) {
			int[] Vd = trace.get(d);
			int k = x - y;
			int prevK;
			boolean down;
			if (k == -d || (k != d && Vd[offset + k - 1] < Vd[offset + k + 1])) {
				prevK = k + 1;
				down = true;
			} else {
				prevK = k - 1;
				down = false;
			}
			int prevX = Vd[offset + prevK];
			int prevY = prevX - prevK;
			while (x > prevX && y > prevY) {
				x--;
				y--;
				rev.add(new Edit<>(Op.EQUAL, Collections.singletonList(a.get(x))));
			}
			if (d == 0)
				break;
			if (down) {
				rev.add(new Edit<>(Op.INSERT, Collections.singletonList(b.get(prevY))));
				x = prevX;
				y = prevY;
			} else {
				rev.add(new Edit<>(Op.DELETE, Collections.singletonList(a.get(prevX))));
				x = prevX;
				y = prevY;
			}
		}

		List<Edit<T>> out = new ArrayList<>();
		for (int i = rev.size() - 1; i >= 0; i--) {
			Edit<T> e = rev.get(i);
			if (!out.isEmpty()) {
				Edit<T> last = out.get(out.size() - 1);
				if (last.op == e.op) {
					List<T> merged = new ArrayList<>(last.data.size() + e.data.size());
					merged.addAll(last.data);
					merged.addAll(e.data);
					out.set(out.size() - 1, new Edit<>(last.op, merged));
					continue;
				}
			}
			out.add(e);
		}
		return out;
	}

	private static List<Character> toChars(String s) {
		List<Character> list = new ArrayList<>(s.length());
		for (int i = 0; i < s.length(); i++)
			list.add(s.charAt(i));
		return list;
	}

	// Inline diff of two strings using character-level Myers
	private static String inlineDiff(String left, String right) {
		List<Edit<Character>> edits = diff(toChars(left), toChars(right));
		StringBuilder sb = new StringBuilder(left.length() + right.length() + 32);
		for (Edit<Character> e : edits) {
			switch (e.op) {
			case EQUAL:
				for (Character c : e.data)
					sb.append(c);
				break;
			case DELETE:
				sb.append("[-");
				for (Character c : e.data)
					sb.append(c);
				sb.append("-]");
				break;
			case INSERT:
				sb.append("{+");
				for (Character c : e.data)
					sb.append(c);
				sb.append("+}");
				break;
			}
		}
		return sb.toString();
	}

	// Render line-level edits with inline character diffs where possible
	private static void printWithInline(List<Edit<String>> lineEdits) {
		List<String> pendingDel = null;

		for (int i = 0; i < lineEdits.size(); i++) {
			Edit<String> e = lineEdits.get(i);
			if (e.op == Op.EQUAL) {
				// Flush any pending deletes
				if (pendingDel != null) {
					for (String d : pendingDel)
						System.out.println("- " + d);
					pendingDel = null;
				}
				for (String line : e.data)
					System.out.println("  " + line);
			} else if (e.op == Op.DELETE) {
				if (pendingDel == null)
					pendingDel = new ArrayList<>();
				pendingDel.addAll(e.data);
			} else { // INSERT
				if (pendingDel != null) {
					int pairs = Math.min(pendingDel.size(), e.data.size());
					for (int j = 0; j < pairs; j++) {
						String left = pendingDel.get(j);
						String right = e.data.get(j);
						String inline = inlineDiff(left, right);
						System.out.println("- " + left);
						System.out.println("+ " + inline);
					}
					for (int j = pairs; j < pendingDel.size(); j++)
						System.out.println("- " + pendingDel.get(j));
					for (int j = pairs; j < e.data.size(); j++)
						System.out.println("+ " + e.data.get(j));
					pendingDel = null;
				} else {
					for (String line : e.data)
						System.out.println("+ " + line);
				}
			}
		}
		if (pendingDel != null) {
			for (String d : pendingDel)
				System.out.println("- " + d);
		}
	}

	private static List<String> readAllLinesBuffered(String path) throws IOException {
		List<String> lines = new ArrayList<>();
		try (BufferedReader br = new BufferedReader(new FileReader(path))) {
			String line;
			while ((line = br.readLine()) != null) {
				lines.add(line);
			}
		}
		return lines;
	}

	public static void main(String[] args) throws Exception {
		String leftPath = "D:\\Compare\\leftfile.txt";
		String rightPath = "D:\\Compare\\rightfile.txt";

		List<String> A = readAllLinesBuffered(leftPath);
		List<String> B = readAllLinesBuffered(rightPath);

		List<Edit<String>> edits = diff(A, B);
		// Old:
		// for (Edit<String> e : edits) System.out.println(e);
		// New:
		printWithInline(edits);
	}
}
