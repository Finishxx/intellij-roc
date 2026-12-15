// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.psi;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.psi.PsiElement;

public interface RocRecordTypeField extends PsiElement {

  @Nullable
  RocFunctionType getFunctionType();

  @Nullable
  RocInferredType getInferredType();

  @Nullable
  RocInferredTypeVar getInferredTypeVar();

  @Nullable
  RocRecordType getRecordType();

  @Nullable
  RocRecordTypeDefault getRecordTypeDefault();

  @Nullable
  RocTagUnionType getTagUnionType();

  @Nullable
  RocTupleType getTupleType();

  @Nullable
  RocTypeReference getTypeReference();

  @Nullable
  PsiElement getLowerIdent();

  @Nullable
  PsiElement getNamedUnderscore();

  @Nullable
  PsiElement getNoSpaceOpQuestion();

}
