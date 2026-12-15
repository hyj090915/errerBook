package com.errerbook.errerbookbackend.domain.vote.dto.response;

import com.errerbook.errerbookbackend.domain.vote.entity.VoteType;

// 투표, 투표 취소 뒤 화면 숫자와 버튼 상태를 바로 바꿀 수 있게 돌려준다. 취소면 myVote = null
public record VoteResponse(
		int likeCount,
		int dislikeCount,
		VoteType myVote
) {
}
