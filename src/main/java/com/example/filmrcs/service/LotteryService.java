package com.example.filmrcs.service;

import com.example.filmrcs.entity.LotteryRecord;
import com.example.filmrcs.entity.PrizeType;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.repository.LotteryRecordRepository;
import com.example.filmrcs.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class LotteryService {

    private final LotteryRecordRepository lotteryRecordRepository;
    private final UserRepository userRepository;
    private final Random random = new Random();

    private static final int MAX_LOTTERY_COUNT = 8;

    private final List<PrizeType> prizePool;

    @Autowired
    public LotteryService(LotteryRecordRepository lotteryRecordRepository, UserRepository userRepository) {
        this.lotteryRecordRepository = lotteryRecordRepository;
        this.userRepository = userRepository;
        
        this.prizePool = new ArrayList<>();
        for (int i = 0; i < PrizeType.FREE_TICKET.getCount(); i++) {
            prizePool.add(PrizeType.FREE_TICKET);
        }
        for (int i = 0; i < PrizeType.FIVE_YUAN.getCount(); i++) {
            prizePool.add(PrizeType.FIVE_YUAN);
        }
        for (int i = 0; i < PrizeType.ONE_YUAN.getCount(); i++) {
            prizePool.add(PrizeType.ONE_YUAN);
        }
        Collections.shuffle(prizePool);
    }

    public int getRemainingLotteryCount(User user) {
        return MAX_LOTTERY_COUNT - user.getLotteryCount();
    }

    public boolean canLottery(User user) {
        return user.getLotteryCount() < MAX_LOTTERY_COUNT;
    }

    @Transactional(rollbackFor = Exception.class)
    public LotteryResult lottery(User user) {
        if (!canLottery(user)) {
            throw new IllegalStateException("您的抽奖次数已用完");
        }

        int index = random.nextInt(prizePool.size());
        PrizeType prizeType = prizePool.get(index);

        user.setLotteryCount(user.getLotteryCount() + 1);

        if (prizeType == PrizeType.FREE_TICKET) {
            user.setFreeTickets(user.getFreeTickets() + 1);
        } else {
            user.setBalance(user.getBalance() + prizeType.getValue());
        }

        userRepository.save(user);

        LotteryRecord record = new LotteryRecord();
        record.setUser(user);
        record.setPrizeType(prizeType);
        record.setPrizeValue(prizeType.getValue());
        lotteryRecordRepository.save(record);

        return new LotteryResult(prizeType, index);
    }

    public List<LotteryRecord> getUserLotteryRecords(User user) {
        return lotteryRecordRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<PrizeType> getPrizePool() {
        return prizePool;
    }

    public static class LotteryResult {
        private final PrizeType prizeType;
        private final int segmentIndex;

        public LotteryResult(PrizeType prizeType, int segmentIndex) {
            this.prizeType = prizeType;
            this.segmentIndex = segmentIndex;
        }

        public PrizeType getPrizeType() {
            return prizeType;
        }

        public int getSegmentIndex() {
            return segmentIndex;
        }

        public String getPrizeDescription() {
            return prizeType.getDescription();
        }
    }
}
