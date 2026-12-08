// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.psi;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.psi.PsiElement;

public interface RocModuleName extends PsiElement {

  @NotNull
  List<RocImportDirectory> getImportDirectoryList();

  @Nullable
  RocImportRoot getImportRoot();

  @Nullable
  PsiElement getLowerIdent();

  @Nullable
  PsiElement getUpperIdent();

}
