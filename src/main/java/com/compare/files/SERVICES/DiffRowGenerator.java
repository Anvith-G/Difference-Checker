package com.compare.files.SERVICES;

import java.util.ArrayList;
import java.util.List;

import com.compare.files.MODELS.DiffRow;
import com.compare.files.MODELS.DiffRow.Tag;
import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.Chunk;
import com.github.difflib.patch.Patch;

public final class DiffRowGenerator {

	public static final TagRender DEFAULT_OLD = new TagRender() {
		@Override
		public String openTag(Tag tag) {
			return "<span class=\"editOldInline\">";
		}

		@Override
		public String closeTag(Tag tag) {
			return "</span>";
		}
	};

	public static final TagRender DEFAULT_NEW = new TagRender() {
		@Override
		public String openTag(Tag tag) {
			return "<span class=\"editNewInline\">";
		}

		@Override
		public String closeTag(Tag tag) {
			return "</span>";
		}
	};
	private final boolean showInlineDiffs;

	private final DiffAlgorithm diffalgorithm;

	private final InlineDiffer inlineDiffer;

	private DiffRowGenerator(Builder b) {
		this.showInlineDiffs = b.showInlineDiffs;
		this.diffalgorithm = b.algorithm;
		this.inlineDiffer = b.inlineDiffer;
	}

	public static final class Builder {
		private boolean showInlineDiffs;
		private DiffAlgorithm algorithm = new DiffUtilsAlgorithm();
		private InlineDiffer inlineDiffer;
		private TagRender oldTag = DEFAULT_OLD;
		private TagRender newTag = DEFAULT_NEW;

		public Builder oldTag(TagRender r) {
			this.oldTag = r;
			return this;
		}

		public Builder newTag(TagRender r) {
			this.newTag = r;
			return this;
		}

		public Builder showInlineDiffs(boolean v) {
			this.showInlineDiffs = v;
			return this;
		}

		public Builder algorithm(DiffAlgorithm a) {
			this.algorithm = a;
			return this;
		}

		public Builder inlineDiffer(InlineDiffer d) {
			this.inlineDiffer = d;
			return this;
		}

		public DiffRowGenerator build() {
			if (inlineDiffer == null) {
				inlineDiffer = new NoopInlineDiffer(oldTag, newTag);
			}
			return new DiffRowGenerator(this);
		}
	}

	public List<DiffRow> generateDiffRows(List<String> original, List<String> revised) {
		Patch<String> patch = diffalgorithm.compute(original, revised);
		List<DiffRow> out = new ArrayList<>();
		int endpos = 0;
		for (AbstractDelta<String> d : patch.getDeltas()) {
			Chunk<String> src = d.getSource();
			Chunk<String> tgt = d.getTarget();
			for (String line : original.subList(endpos, src.getPosition())) {
				out.add(new DiffRow(Tag.EQUAL, line, line));
			}
			switch (d.getType()) {
			case INSERT:
				for (String r : tgt.getLines())
					out.add(new DiffRow(Tag.INSERT, "", r));
				break;
			case DELETE:
				for (String l : tgt.getLines())
					out.add(new DiffRow(Tag.DELETE, l, ""));
				break;

			case CHANGE:
				if (showInlineDiffs) {
					out.addAll(inlineDiffer.diff(src.getLines(), tgt.getLines()));
				} else {

					int n = Math.max(src.size(), tgt.size());
					for (int i = 0; i < n; i++) {
						String l = i < src.size() ? src.getLines().get(i) : "";
						String r = i < tgt.size() ? tgt.getLines().get(i) : "";
						out.add(new DiffRow(Tag.CHANGE, l, r));
					}
				}
				break;
			default:
				break;

			}
			endpos = src.getPosition() + src.size();

		}
		for (String line : original.subList(endpos, original.size())) {
			out.add(new DiffRow(Tag.EQUAL, line, line));
		}
		return out;

	}

}
