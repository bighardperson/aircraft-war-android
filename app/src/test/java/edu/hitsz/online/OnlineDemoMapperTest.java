package edu.hitsz.online;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class OnlineDemoMapperTest {
    @Test
    public void scoreForRemotePilot_isDeterministic() {
        int score = OnlineDemoMapper.scoreForRemotePilot(3, "Maverick", "Shanghai", "Sky Lab");
        assertEquals(7102, score);
    }

    @Test
    public void modeForRemotePilot_cyclesByIdentifier() {
        assertEquals("简单模式", OnlineDemoMapper.modeForRemotePilot(3));
        assertEquals("普通模式", OnlineDemoMapper.modeForRemotePilot(4));
        assertEquals("困难模式", OnlineDemoMapper.modeForRemotePilot(5));
    }

    @Test
    public void latencyLabel_matchesThresholds() {
        assertEquals("优秀", OnlineDemoMapper.latencyLabel(120));
        assertEquals("稳定", OnlineDemoMapper.latencyLabel(420));
        assertEquals("偏慢", OnlineDemoMapper.latencyLabel(900));
        assertEquals("较差", OnlineDemoMapper.latencyLabel(1800));
        assertTrue(OnlineDemoMapper.latencyLabel(0).contains("未知"));
    }
}
