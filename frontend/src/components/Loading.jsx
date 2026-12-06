import { LinesSkeleton } from './Skeleton.jsx'

/** Generic loading placeholder: shimmering text lines. Lists use the shaped skeletons from Skeleton.jsx. */
export default function Loading({ lines = 3 }) {
  return <LinesSkeleton lines={lines} />
}
