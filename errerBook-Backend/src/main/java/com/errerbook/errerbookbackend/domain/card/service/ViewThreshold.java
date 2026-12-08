package com.errerbook.errerbookbackend.domain.card.service;

// 조회 구간: 10, 50, 100, 500, 1000, 5000 … 에 닿는 순간만 점수를 재계산한다.
final class ViewThreshold {

	private ViewThreshold() {
	}

	static boolean isReached(int viewCount) {
		for (long step = 10; step <= viewCount; step *= 10) {
			if (viewCount == step || viewCount == step * 5) {
				return true;
			}
		}
		return false;
	}
}
