#pragma once
#include <cmath>

// Conservative display policy, not a calibrated correctness probability.
struct DraftGate {
    double sum = 0;
    int count = 0;
    bool eligible = true;
    void token(float p) {
        if (!std::isfinite(p) || p < 0.5f || p > 1.f) eligible = false;
        sum += p;
        ++count;
    }
    bool accepts(float silence) const {
        return eligible && count > 0 && std::isfinite(silence) && silence >= 0.f &&
               silence < 0.5f && sum / count >= static_cast<double>(0.9f);
    }
};
