package org.test.test1.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.test.test1.entity.Dispute;
import org.test.test1.entity.Vote;
import org.test.test1.mapper.DisputeMapper;
import org.test.test1.mapper.VoteMapper;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DisputeService {

    @Autowired
    private DisputeMapper disputeMapper;

    @Autowired
    private VoteMapper voteMapper;

    public boolean publish(String title, String description, String optionA, String optionB, Integer creatorId) {
        Dispute dispute = new Dispute();
        dispute.setTitle(title);
        dispute.setDescription(description);
        dispute.setOptionA(optionA);
        dispute.setOptionB(optionB);
        dispute.setCreatorId(creatorId);
        dispute.setStatus("投票中");
        dispute.setVoteDeadline(LocalDateTime.now().plusHours(24));
        return disputeMapper.insert(dispute) > 0;
    }

    public List<Dispute> findAll() {
        List<Dispute> list = disputeMapper.findAll();
        for (Dispute d : list) {
            autoResolveIfExpired(d);
        }
        return list;
    }

    public List<Dispute> findByCreatorId(Integer creatorId) {
        List<Dispute> list = disputeMapper.findByCreatorId(creatorId);
        for (Dispute d : list) {
            autoResolveIfExpired(d);
        }
        return list;
    }

    public Dispute getDetail(Integer disputeId) {
        Dispute dispute = disputeMapper.findById(disputeId);
        if (dispute != null) {
            autoResolveIfExpired(dispute);
        }
        return dispute;
    }

    public int[] getVoteCounts(Integer disputeId) {
        int countA = voteMapper.countByDisputeIdAndChoice(disputeId, "A");
        int countB = voteMapper.countByDisputeIdAndChoice(disputeId, "B");
        return new int[]{countA, countB};
    }

    public String vote(Integer disputeId, Integer userId, String choice) {
        Dispute dispute = disputeMapper.findById(disputeId);
        if (dispute == null) {
            return "案件不存在";
        }

        if (dispute.getCreatorId().equals(userId)) {
            return "不能给自己的案件投票";
        }

        if (!"投票中".equals(dispute.getStatus())) {
            return "该案件已裁决，无法投票";
        }

        if (dispute.getVoteDeadline().isBefore(LocalDateTime.now())) {
            autoResolve(dispute);
            return "投票已截止";
        }

        Vote existing = voteMapper.findByDisputeIdAndUserId(disputeId, userId);
        if (existing != null) {
            return "你已经投过票了";
        }

        Vote vote = new Vote();
        vote.setDisputeId(disputeId);
        vote.setUserId(userId);
        vote.setChoice(choice);
        voteMapper.insert(vote);
        return null;
    }

    private void autoResolveIfExpired(Dispute dispute) {
        if ("投票中".equals(dispute.getStatus())
                && dispute.getVoteDeadline().isBefore(LocalDateTime.now())) {
            autoResolve(dispute);
        }
    }

    private void autoResolve(Dispute dispute) {
        int countA = voteMapper.countByDisputeIdAndChoice(dispute.getId(), "A");
        int countB = voteMapper.countByDisputeIdAndChoice(dispute.getId(), "B");

        String result;
        if (countA > countB) {
            result = "A获胜";
        } else if (countB > countA) {
            result = "B获胜";
        } else {
            result = "平局";
        }

        disputeMapper.updateResult(dispute.getId(), "已裁决", result);
        dispute.setStatus("已裁决");
        dispute.setResult(result);
    }

    public boolean deleteDispute(Integer disputeId, Integer userId, String role) {
        Dispute dispute = disputeMapper.findById(disputeId);
        if (dispute == null) {
            throw new RuntimeException("案件不存在");
        }
        if (!"admin".equals(role) && !dispute.getCreatorId().equals(userId)) {
            throw new RuntimeException("无权删除他人案件");
        }
        return disputeMapper.deleteById(disputeId) > 0;
    }
}