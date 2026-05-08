import { sumLineCentsCb } from './money';

describe('legacy money', () => {
  it('sums via callback', (done) => {
    sumLineCentsCb(10, 5, (err, n) => {
      expect(err).toBeNull();
      expect(n).toBe(50);
      done();
    });
  });
});
