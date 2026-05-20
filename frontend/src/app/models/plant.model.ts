import { CareTip } from './care-tip.model';
import { Category } from './category.model';

export interface Plant {
  id: number;
  name: string;
  scientificName: string;
  category: Category;
  lightRequirement: string;
  wateringFrequency: string;
  humidityRequirement: string;
  description: string;
  toxicityLevel: string;
  imageUrl: string;
  careTips?: CareTip[];
}
