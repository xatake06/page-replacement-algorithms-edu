package algorithms;

import java.util.ArrayList;
import java.util.List;

import protocol.ReplacementResult;
import protocol.StepSnapshot;

public class Clock implements PageReplacementAlgorithm {

	@Override
	public String getName() {
		return "Clock";
	}

	@Override
	public String getDescription() {
		return "Алгоритм замещения страниц, использующий циклический указатель и бит обращения для предоставления страницам второго шанса перед вытеснением.";
	}
	@Override
	public ReplacementResult run(List<Integer> referenseSequence, List<Integer> initialFrames) {
		List<Boolean> defaultReferenceBits = new ArrayList<>();
		for (int i = 0; i < initialFrames.size(); i++) {
			defaultReferenceBits.add(false);
		}
		return run(referenseSequence, initialFrames, defaultReferenceBits);
	}
	public ReplacementResult run(List<Integer> referenseSequence, List<Integer> initialFrames, List<Boolean> initialReferenceBits) {
		if (referenseSequence == null || initialFrames == null || initialReferenceBits == null) {
		    throw new IllegalArgumentException("Входные списки не могут быть пустыми!");
		}
		if (initialFrames.isEmpty()) {
		    throw new IllegalArgumentException("Количество фреймов должно быть больше 0!");
		}
		if (initialReferenceBits.size() != initialFrames.size()) {
			throw new IllegalArgumentException("Размер списков референсных битов и изначальных фреймов не может различаться!");
		}
		List<Integer> frames = new ArrayList<>(initialFrames);
		List<Boolean> referenceBits = new ArrayList<>(initialReferenceBits);
		int stepCount = 0;
		int pageFaults = 0;
		int pointer = 0;
		List<StepSnapshot> steps = new ArrayList<>();
		for (int page : referenseSequence) {
			stepCount++;
			if (frames.contains(page)) {
				referenceBits.set(frames.indexOf(page), true);
				steps.add(new StepSnapshot(stepCount, page, List.copyOf(frames), false));
			}
			else {
				if (frames.contains(-1)) {
					int emptyIndex = frames.indexOf(-1);
					frames.set(emptyIndex, page);
					referenceBits.set(emptyIndex, true);
					pointer = (emptyIndex + 1) % frames.size();
				}
				else {
					while (true){
						if (referenceBits.get(pointer)) {
							referenceBits.set(pointer, false);
						}
						else {
							frames.set(pointer, page);
							referenceBits.set(pointer, true);
							pointer = (pointer + 1) % frames.size();
							break;
						}
						pointer = (pointer + 1) % frames.size();
					}
				}
				steps.add(new StepSnapshot(stepCount, page, List.copyOf(frames), true));
				pageFaults++;
			}
		}
		return new ReplacementResult(getName(), pageFaults, steps);
	}

}

