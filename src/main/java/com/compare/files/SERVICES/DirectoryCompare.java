package com.compare.files.SERVICES;

import java.util.HashSet;
import java.util.Set;

public class DirectoryCompare {
	public static class DirectoryResult {
		public final Set<String> onlyInLeft;
		public final Set<String> onlyInRight;
		public final Set<String> differential;
		public final Set<String> identical;

		public DirectoryResult(Set<String> onlyInLeft, Set<String> onlyInRight, Set<String> differential,
				Set<String> identical) {
			super();
			this.onlyInLeft = onlyInLeft;
			this.onlyInRight = onlyInRight;
			this.differential = differential;
			this.identical = identical;
		}

	}
	

}
