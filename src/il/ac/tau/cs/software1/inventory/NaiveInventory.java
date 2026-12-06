package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] collectibles;
	private int count;

	public NaiveInventory() {
		this.collectibles = new Collectible[INITIAL_CAPACITY];
		this.count = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (collectible == null) {
			return;
		}
		if (count == collectibles.length) {
			Collectible[] resized = new Collectible[collectibles.length * 2];
			for (int i = 0; i < count; i++) {
				resized[i] = collectibles[i];
			}
			collectibles = resized;
		}
		collectibles[count] = collectible;
		count++;
	}

	@Override
	public float getTotalWeight() {
		float totalWeight = 0.f;
		for (int i = 0; i < count; i++) {
			if (collectibles[i] != null) {
				totalWeight += collectibles[i].getWeight();
			}
		}
		return totalWeight;
	}

	@Override
	public int getCurrentCount() {
		return count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return collectibles;
	}
}