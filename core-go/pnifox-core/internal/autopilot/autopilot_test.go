package autopilot

import (
	"testing"
	"time"
)

func TestSelectStrategyDetectsSNIDPI(t *testing.T) {
	diag := SelectStrategy(false, true, false, 0, 140*time.Millisecond)
	if diag.Strategy != StrategyRecordSplitStrong {
		t.Fatalf("expected %s, got %s", StrategyRecordSplitStrong, diag.Strategy)
	}
	if !diag.FragConfig.TLSRecordSplit || diag.PreWarmTTL != 9*time.Second {
		t.Fatalf("expected aggressive TLSRecordSplit + 9s PreWarmTTL")
	}
}

func TestSelectStrategyDetectsUDPRestriction(t *testing.T) {
	diag := SelectStrategy(true, true, false, 90*time.Millisecond, 100*time.Millisecond)
	if diag.Strategy != StrategyPreFreezeRotate {
		t.Fatalf("expected %s, got %s", StrategyPreFreezeRotate, diag.Strategy)
	}
}

func TestSelectStrategyHealthyNetwork(t *testing.T) {
	diag := SelectStrategy(true, true, true, 70*time.Millisecond, 80*time.Millisecond)
	if diag.Strategy != StrategyRecordSplitLight {
		t.Fatalf("expected %s, got %s", StrategyRecordSplitLight, diag.Strategy)
	}
}
