package algorithms;

import java.util.ArrayList;
import java.util.List;

import protocol.ReplacementResult;
import protocol.StepSnapshot;

public class LRU implements PageReplacementAlgorithm{
	
	@Override
	public String getName() {
		return "LRU";
	}

	@Override
	public String getDescription() {
		return "Алгоритм замещения страниц, при котором замещается страница, к которой не обращались дольше всего.";
	}

	@Override
	public ReplacementResult run(List<Integer> referenseSequence, List<Integer> initialFrames) {
		List<Integer> defaultCallOrder = new ArrayList<>();
		for (int page : initialFrames) {
			if (page != -1) {
				defaultCallOrder.addFirst(page);
			}
		}
		return run(referenseSequence, initialFrames, defaultCallOrder);
	}
	
	public ReplacementResult run(List<Integer> referenseSequence, List<Integer> initialFrames, List<Integer> initialCallOrder) {
		if (referenseSequence == null || initialFrames == null || initialCallOrder == null) {
		    throw new IllegalArgumentException("Входные списки не могут быть пустыми!");
		}
		if (initialFrames.isEmpty()) {
		    throw new IllegalArgumentException("Количество фреймов должно быть больше 0!");
		}
		if (!initialFrames.containsAll(initialCallOrder)) {
		    throw new IllegalArgumentException("Входные списки фреймов и изначального порядка вызовов не соответствуют друг другу!");
		}
		for (int frame : initialFrames) {
			if (frame == -1) {
				continue;
			}
			int frameAmount = 0;
			for (int frameOrdered : initialCallOrder) {
				if (frame == frameOrdered) {
					frameAmount++;
				}
			}
			if (frameAmount != 1) {
				throw new IllegalArgumentException("Входные списки фреймов и изначального порядка вызовов не соответствуют друг другу!");
			}
		}
		List<Integer> frames = new ArrayList<>(initialFrames);
		List<Integer> order = new ArrayList<>(initialCallOrder);
		int stepCount = 0;
		int pageFaults = 0;
		List<StepSnapshot> steps = new ArrayList<>();
		for (int page : referenseSequence) {
			stepCount++;
			if (frames.contains(page)) {
				order.remove(order.indexOf(page));
				order.addFirst(page);
				steps.add(new StepSnapshot(stepCount, page, List.copyOf(frames), false));
			}
			else {
				if (frames.contains(-1)) {
					frames.set(frames.indexOf(-1), page);
					order.addFirst(page);  
				}
				else {
				frames.set(frames.indexOf(order.getLast()), page);
				order.removeLast();
				order.addFirst(page);
				}
				steps.add(new StepSnapshot(stepCount, page, List.copyOf(frames), true));
				pageFaults++;
			}
		}
		return new ReplacementResult(getName(), pageFaults, steps);
	}
}

